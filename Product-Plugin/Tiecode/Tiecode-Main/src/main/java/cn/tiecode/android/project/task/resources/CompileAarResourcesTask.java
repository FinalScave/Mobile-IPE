package cn.tiecode.android.project.task.resources;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.annotation.TaskOutput;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.aapt.Aapt2CompileParams;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import cn.tiecode.android.project.task.CacheName;
import cn.tiecode.android.project.task.compile.AndroidCompileWithTiecodecTask;
import cn.tiecode.android.project.task.process.ProcessAarTask;
import cn.tiecode.compiler.platform.android.AndroidLib;
import cn.tiecode.compiler.platform.android.AndroidOutput;
import cn.tiecode.foundation.task.DependOnTasks;

@DependOnTasks({
        AndroidCompileWithTiecodecTask.class,
        ProcessAarTask.class
})
public class CompileAarResourcesTask extends Aapt2Task {
    public final static String ID = "compileAarResources";
    public final static String NAME = "编译依赖库资源文件";
    private List<File> aarDirs;
    @TaskOutput
    private List<String> outputFlatFiles = new ArrayList<>();

    public CompileAarResourcesTask(ToolchainService tools) {
        super(tools);
    }

    @TaskOutput
    public List<String> getOutputFlatFiles() {
        return outputFlatFiles;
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
        outputFlatFiles.clear();
        this.aarDirs = scanNeedCompileAarDir();
        if (aarDirs == null) {
            setState(TaskState.NO_SOURCE);
        } else if (aarDirs.isEmpty()) {
            setState(TaskState.UP_TO_DATE);
        } else {
            setState(TaskState.PREPARE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        for (File aarDir : aarDirs) {
            try {
                String outputPath = getIntermediatePath(aarDir.getName());
                File outputDir = new File(outputPath);
                if (!outputDir.exists()) {
                    outputDir.mkdir();
                }
                compileAarRes(aarDir, outputPath);
                scanFlatFiles(outputDir, outputFlatFiles);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private List<File> scanNeedCompileAarDir() {
        String aarExtractPath = project.getTasks().getTask(ProcessAarTask.ID).getIntermediatePath();
        AndroidCompileWithTiecodecTask task = (AndroidCompileWithTiecodecTask) project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        AndroidOutput output = task.getOutput();
        if (output.libs.length == 0) {
            return null;
        }
        List<File> result = new LinkedList<>();
        boolean hasAar = false;
        for (AndroidLib libFile : output.libs) {
            File file = libFile.file;
            if (file.getName().endsWith(".aar")) {
                hasAar = true;
                String cacheName = CacheName.get(file.getPath());
                String outputPath = getIntermediatePath(cacheName);
                File outputDir = new File(outputPath);
                if (!outputDir.exists()) {
                    File aarExtractDir = new File(aarExtractPath, cacheName);
                    result.add(aarExtractDir);
                } else {
                    // 已经编译过.flat，扫描所有.flat加入到已编译flat列表
                    scanFlatFiles(outputDir, outputFlatFiles);
                }
            }
        }
        if (result.isEmpty() && !hasAar) {
            return null;
        }
        return result;
    }


    private void compileAarRes(File aarExtractDir, String outputPath) throws IOException {
        //扫描aar res资源并编译
        File resDir = new File(aarExtractDir, "res");
        if (!resDir.exists()) {
            return;
        }
        Set<String> resFiles = scanResFiles(resDir);
        if (resFiles.isEmpty()) {
            return;
        }

        Aapt2CompileParams params = new Aapt2CompileParams();
        params.options = new String[]{"--no-crunch"};
        params.sourcePaths = resFiles;
        params.flatOutputDirPath = outputPath;
        int exitCode = getTool(Tool.AAPT2).compile(params, ((logLevel, line) -> {
            printAapt2Message(line);
        }));
        if (exitCode != 0) {
            throw new RuntimeException("编译aar资源失败：" + aarExtractDir);
        }
    }
}
