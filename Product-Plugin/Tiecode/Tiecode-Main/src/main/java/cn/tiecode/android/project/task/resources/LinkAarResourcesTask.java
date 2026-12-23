package cn.tiecode.android.project.task.resources;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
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
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import cn.tiecode.android.project.task.compile.AndroidCompileWithTiecodecTask;
import cn.tiecode.android.project.task.process.ProcessAarTask;
import cn.tiecode.foundation.task.DependOnTasks;

@DependOnTasks({
        AndroidCompileWithTiecodecTask.class,
        CompileAarResourcesTask.class,
})
public class LinkAarResourcesTask extends Aapt2Task {
    public final static String ID = "linkAarResources";
    public final static String NAME = "链接依赖库资源文件";
    public final static String R_TXT_NAME = "R.txt";
    public final static String STABLE_IDS_NAME = "libs-ids.txt";
    public final static String RCLASS_DIR_NAME = "rclass";

    public LinkAarResourcesTask(ToolchainService tools) {
        super(tools);
    }

    @TaskOutput
    public String getRClassDir() {
        return getIntermediatePath(RCLASS_DIR_NAME);
    }

    @TaskOutput
    public String getStableIdsPath() {
        return getIntermediatePath(STABLE_IDS_NAME);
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
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
        Task compileAarResTask = project.getTasks().getTask(CompileAarResourcesTask.ID);
        if (compileAarResTask.getState() == TaskState.NO_SOURCE) {
            setState(TaskState.NO_SOURCE);
            return;
        }
        if (!new File(getIntermediatePath(STABLE_IDS_NAME)).exists()) {
            setState(TaskState.PREPARE);
            return;
        }
        setState(compileAarResTask.getState());
    }

    @Override
    public void execute() throws TaskInterruptError {
        AndroidSdk androidSdk = getTool(Tool.ANDROID_SDK);
        tools.checkToolAndInstall(androidSdk, () -> logger.info("安装Android SDK..."));
        // 写出一个临时的AndroidManifest.xml
        AndroidCompileWithTiecodecTask compileWithTiecodecTask =
                (AndroidCompileWithTiecodecTask) project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        String packageName = compileWithTiecodecTask.getOutput().productInfo.packageName;
        String manifestPath = getIntermediatePath("internal.xml");
        try {
            FileUtils.writeFile("<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                    "    package=\"" + packageName + "\">\n" +
                    "</manifest>", manifestPath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Aapt2 aapt2 = getTool(Tool.AAPT2);
        Aapt2LinkParams params = new Aapt2LinkParams();
        params.sdkPath = androidSdk.getAndroidJarPath();
        params.outputApkPath = "/dev/null";
        params.minSdkVersion = String.valueOf(project.configModel.minSdk);
        params.targetSdkVersion = String.valueOf(project.configModel.targetSdk);
        params.versionCode = String.valueOf(project.configModel.versionCode);
        params.versionName = String.valueOf(project.configModel.versionName);
        params.inputManifestPath = manifestPath;
        params.outputSymbolPath = getIntermediatePath(R_TXT_NAME);
        String idsFilePath = getIntermediatePath(STABLE_IDS_NAME);
        params.emitIdsPath = idsFilePath;
        if (new File(idsFilePath).exists()) {
            params.stableIdsPath = idsFilePath;
        }
        CompileAarResourcesTask compileAarResourcesTask = (CompileAarResourcesTask) project.getTasks().getTask(CompileAarResourcesTask.ID);
        params.inputFlatFiles = compileAarResourcesTask.getOutputFlatFiles();
        params.options = new String[]{"--auto-add-overlay", "--no-version-vectors"};
        PerformanceReporter.getInstance().onBegin("LinkAarResourcesTask.link");
        int exitCode = aapt2.link(params, ((logLevel, line) -> {
            printAapt2Message(line);
        }));
        PerformanceReporter.getInstance().onEnd("LinkAarResourcesTask.link");
        if (exitCode != 0) {
            throw new RuntimeException("链接资源文件错误");
        }
        try {
            PerformanceReporter.getInstance().onBegin("LinkAarResourcesTask.generateRClass");
            generateRClass();
            PerformanceReporter.getInstance().onEnd("LinkAarResourcesTask.generateRClass");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        PerformanceReporter.getInstance().printPerformanceReport();
    }

    private void generateRClass() throws IOException {
        String rTxtPath = getIntermediatePath(R_TXT_NAME);
        Map<String, List<RClassGenerator.ResourceEntry>> entries = RClassGenerator.parseRTxt(new File(rTxtPath));
        ProcessAarTask processAarTask =
                (ProcessAarTask) project.getTasks().getTask(ProcessAarTask.ID);
        RClassGenerator.generateAll(processAarTask.getExtraRPackages(), entries, new File(getRClassDir()));
    }
}
