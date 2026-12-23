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
import cn.tiecode.compiler.platform.android.AndroidOutput;
import cn.tiecode.foundation.task.DependOnTasks;

@DependOnTasks({
        AndroidCompileWithTiecodecTask.class,
})
public class CompileExtraResourcesTask extends Aapt2Task {
    public final static String ID = "compileExtraResources";
    public final static String NAME = "编译附加资源文件";
    private List<File> needCompileResDirs;
    @TaskOutput
    private List<String> outputFlatFiles = new ArrayList<>();

    public CompileExtraResourcesTask(ToolchainService tools) {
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
        this.needCompileResDirs = scanNeedCompileResDirs();
        if (needCompileResDirs == null) {
            setState(TaskState.NO_SOURCE);
        } else if (needCompileResDirs.isEmpty()) {
            setState(TaskState.UP_TO_DATE);
        } else {
            setState(TaskState.PREPARE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        try {
            for (File resDir : needCompileResDirs) {
                File flatDir = compileRes(resDir);
                scanFlatFiles(flatDir, outputFlatFiles);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private List<File> scanNeedCompileResDirs() {
        AndroidCompileWithTiecodecTask task = (AndroidCompileWithTiecodecTask) project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        AndroidOutput output = task.getOutput();
        if (output.productInfo.extraResDirs.length == 0) {
            return null;
        }
        List<File> result = new LinkedList<>();
        for (String resDir : output.productInfo.extraResDirs) {
            String cacheName = CacheName.get(resDir);
            File flatDir = new File(getIntermediatePath(), cacheName);
            if (!flatDir.exists()) {
                result.add(new File(resDir));
            } else {
                scanFlatFiles(flatDir, outputFlatFiles);
            }
        }
        return result;
    }

    private File compileRes(File resDir) throws IOException {
        String cacheName = CacheName.get(resDir.getPath());
        File flatDir = new File(getIntermediatePath(), cacheName);
        if (!flatDir.exists()) {
            flatDir.mkdir();
        }
        Set<String> resFiles = scanResFiles(resDir);
        Aapt2CompileParams params = new Aapt2CompileParams();
        params.flatOutputDirPath = flatDir.getPath();
        params.sourcePaths = resFiles;
        params.options = new String[]{"--no-crunch"};
        int exitCode = getTool(Tool.AAPT2).compile(params, ((logLevel, line) -> {
            printAapt2Message(line);
        }));
        if (exitCode != 0) {
            throw new RuntimeException("编译附加资源错误：" + resDir);
        }
        return flatDir;
    }
}
