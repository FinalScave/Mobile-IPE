package cn.tiecode.android.project.task.resources;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.project.task.PerformanceReporter;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.annotation.TaskOutput;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.aapt.Aapt2;
import com.rapid.api.project.toolchain.android.aapt.Aapt2LinkParams;
import com.rapid.api.project.toolchain.android.sdk.AndroidSdk;
import com.rapid.toolchain.android.res.RClassGenerator;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.project.task.CacheName;
import cn.tiecode.android.project.task.compile.AndroidCompileWithTiecodecTask;
import cn.tiecode.android.project.task.manifest.MergeManifestTask;
import cn.tiecode.android.project.task.process.ProcessAarTask;
import cn.tiecode.compiler.platform.android.AndroidLib;
import cn.tiecode.compiler.platform.android.AndroidOutput;
import cn.tiecode.foundation.task.DependOnTasks;

@DependOnTasks({
        AndroidCompileWithTiecodecTask.class,
        CompileProjectResourcesTask.class,
        CompileAarResourcesTask.class,
        CompileExtraResourcesTask.class,
        MergeManifestTask.class
})
public class LinkAppResourcesTask extends Aapt2Task {
    public final static String ID = "linkAppResources";
    public final static String NAME = "链接项目资源文件";
    public final static String RES_APK_NAME = "res.ap_";
    public final static String R_TXT_NAME = "R.txt";
    public final static String RCLASS_DIR_NAME = "rclass";

    public LinkAppResourcesTask(ToolchainService tools) {
        super(tools);
    }

    @TaskOutput
    public String getRClassDir() {
        return getIntermediatePath(RCLASS_DIR_NAME);
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public void execute() throws TaskInterruptError {
        AndroidSdk androidSdk = getTool(Tool.ANDROID_SDK);
        tools.checkToolAndInstall(androidSdk, () -> logger.info("安装Android SDK..."));

        Task compileTiecodeTask = project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        Task mergeManifestTask = project.getTasks().getTask(MergeManifestTask.ID);
        Aapt2 aapt2 = getTool(Tool.AAPT2);
        Aapt2LinkParams params = new Aapt2LinkParams();
        params.sdkPath = androidSdk.getAndroidJarPath();
        params.outputApkPath = getIntermediatePath(RES_APK_NAME);
        params.minSdkVersion = String.valueOf(project.configModel.minSdk);
        params.targetSdkVersion = String.valueOf(project.configModel.targetSdk);
        params.versionCode = String.valueOf(project.configModel.versionCode);
        params.versionName = String.valueOf(project.configModel.versionName);
        String mergedManifestPath = mergeManifestTask.getIntermediatePath(MergeManifestTask.MANIFEST_NAME);
        if (new File(mergedManifestPath).exists()) { // 可能不需要合并清单的任务
            params.inputManifestPath = mergedManifestPath;
        } else {
            params.inputManifestPath = compileTiecodeTask.getIntermediatePath(TiecodeAppProject.TARGET_MANIFEST_NAME);
        }
        PerformanceReporter.getInstance().onBegin("LinkAppResources.scanFlatFiles");
        params.inputFlatFiles = scanFlatFiles();
        PerformanceReporter.getInstance().onEnd("LinkAppResources.scanFlatFiles");
        String assetsPath = compileTiecodeTask.getIntermediatePath(TiecodeAppProject.TARGET_DIR_ASSETS);
        List<String> assetsPathCollection = new ArrayList<>();
        if (new File(assetsPath).exists()) {
            assetsPathCollection.add(assetsPath);
        }
        assetsPathCollection.addAll(scanAssetsPath());
        if (!assetsPathCollection.isEmpty()) {
            params.inputAssetsDirs = assetsPathCollection;
        }
        params.outputSymbolPath = getIntermediatePath(R_TXT_NAME);
        // 使用LinkAarResourcesTask生成的稳定id
        LinkAarResourcesTask linkAarResourcesTask = (LinkAarResourcesTask) project.getTasks().getTask(LinkAarResourcesTask.ID);
        if (linkAarResourcesTask.getState() != TaskState.NO_SOURCE) {
            params.stableIdsPath = linkAarResourcesTask.getStableIdsPath();
        }
        params.options = new String[]{"--auto-add-overlay", "--no-version-vectors"};
        PerformanceReporter.getInstance().onBegin("LinkAppResources.link");
        int exitCode = aapt2.link(params, ((logLevel, line) -> {
            printAapt2Message(line);
        }));
        PerformanceReporter.getInstance().onEnd("LinkAppResources.link");
        if (exitCode != 0) {
            throw new RuntimeException("链接资源文件错误");
        }
        try {
            PerformanceReporter.getInstance().onBegin("LinkAppResources.generateRClass");
            generateRClass();
            PerformanceReporter.getInstance().onEnd("LinkAppResources.generateRClass");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        PerformanceReporter.getInstance().printPerformanceReport();
    }

    private void generateRClass() throws IOException {
        String rTxtPath = getIntermediatePath(R_TXT_NAME);
        Map<String, List<RClassGenerator.ResourceEntry>> entries = RClassGenerator.parseRTxt(new File(rTxtPath));
        AndroidCompileWithTiecodecTask task =
                (AndroidCompileWithTiecodecTask) project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        RClassGenerator.generateRForPackage(task.getOutput().productInfo.rNamespace, entries, new File(getRClassDir()));
    }

    private List<String> scanAssetsPath() {
        String processLibraryPath = project.getTasks().getTask(ProcessAarTask.ID).getIntermediatePath();
        AndroidCompileWithTiecodecTask task =
                (AndroidCompileWithTiecodecTask) project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        AndroidOutput output = task.getOutput();
        List<String> assetsPaths = new ArrayList<>();
        for (AndroidLib libFile : output.libs) {
            File file = libFile.file;
            if (file.getName().endsWith(".aar")) {
                String cacheName = CacheName.get(file.getPath());
                File libraryExtractDir = new File(processLibraryPath, cacheName);
                File[] resFiles = libraryExtractDir.listFiles();
                if (resFiles == null) continue;
                for (File resFile : resFiles) {
                    if (resFile.isDirectory() && resFile.getName().equals("assets")) {
                        assetsPaths.add(resFile.getPath());
                    }
                }
            }
        }
        return assetsPaths;
    }

    private List<String> scanFlatFiles() {
        List<String> flatFiles = new ArrayList<>();
        CompileAarResourcesTask compileAarResourcesTask = (CompileAarResourcesTask) project.getTasks().getTask(CompileAarResourcesTask.ID);
        flatFiles.addAll(compileAarResourcesTask.getOutputFlatFiles());
        CompileExtraResourcesTask compileExtraResourcesTask = (CompileExtraResourcesTask) project.getTasks().getTask(CompileExtraResourcesTask.ID);
        flatFiles.addAll(compileExtraResourcesTask.getOutputFlatFiles());
        CompileProjectResourcesTask compileProjectResourcesTask = (CompileProjectResourcesTask) project.getTasks().getTask(CompileProjectResourcesTask.ID);
        flatFiles.addAll(compileProjectResourcesTask.getOutputFlatFiles());
        return flatFiles;
    }

    /*private void addCompiledAarResFiles(List<String> flatFiles) {
        String compiledResPath = project.getTasks().getTask(CompileAarResourcesTask.ID).getIntermediatePath();
        AndroidCompileWithTiecodecTask task =
                (AndroidCompileWithTiecodecTask) project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        AndroidOutput output = task.getOutput();
        for (AndroidLib libFile : output.getLibraries()) {
            File file = libFile.file;
            if (file.getName().endsWith(".aar")) {
                String cacheName = CacheName.get(file.getPath());
                File compiledResDir = new File(compiledResPath, cacheName);
                File[] resFiles = compiledResDir.listFiles();
                if (resFiles == null) continue;
                for (File resFile : resFiles) {
                    flatFiles.add(resFile.getPath());
                }
            }
        }
    }

    private void addCompiledExtraResFiles(List<String> flatFiles) {
        String compiledResPath = project.getTasks().getTask(CompileExtraResourcesTask.ID).getIntermediatePath();
        AndroidCompileWithTiecodecTask task =
                (AndroidCompileWithTiecodecTask) project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        AndroidOutput output = task.getOutput();
        for (File extraResDir : output.getExtraResDirs()) {
            String cacheName = CacheName.get(extraResDir.getPath());
            File flatDir = new File(compiledResPath, cacheName);
            File[] resFiles = flatDir.listFiles();
            if (resFiles == null) return;
            for (File resFile : resFiles) {
                flatFiles.add(resFile.getPath());
            }
        }
    }

    private void addCompiledProjectResFiles(List<String> flatFiles) {
        String compiledResPath = project.getTasks().getTask(CompileProjectResourcesTask.ID).getIntermediatePath();
        File[] resFiles = new File(compiledResPath).listFiles();
        if (resFiles == null) return;
        for (File resFile : resFiles) {
            flatFiles.add(resFile.getPath());
        }
    }*/
}
