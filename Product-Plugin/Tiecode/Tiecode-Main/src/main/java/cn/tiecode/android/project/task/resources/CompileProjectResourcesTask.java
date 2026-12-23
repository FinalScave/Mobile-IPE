package cn.tiecode.android.project.task.resources;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.annotation.TaskOutput;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.aapt.Aapt2CompileParams;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.project.task.compile.AndroidCompileWithTiecodecTask;
import cn.tiecode.foundation.task.DependOnTasks;

@DependOnTasks({
        AndroidCompileWithTiecodecTask.class
})
public class CompileProjectResourcesTask extends Aapt2Task {
    public final static String ID = "compileProjectResources";
    public final static String NAME = "编译项目资源文件";

    @TaskOutput
    private List<String> outputFlatFiles = new ArrayList<>();

    public CompileProjectResourcesTask(ToolchainService tools) {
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
    }

    @Override
    public void execute() throws TaskInterruptError {
        Aapt2CompileParams params = new Aapt2CompileParams();
        params.options = new String[]{"--no-crunch"};
        try {
            Set<String> projectCompileSet = getProjectCompileSet();
            params.sourcePaths = projectCompileSet;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        params.flatOutputDirPath = getIntermediatePath();
        int exitCode = getTool(Tool.AAPT2).compile(params, ((logLevel, line) -> {
            printAapt2Message(line);
        }));
        if (exitCode != 0) {
            throw new RuntimeException("编译项目资源文件失败");
        }
        scanFlatFiles(new File(getIntermediatePath()), outputFlatFiles);
    }

    private Set<String> getProjectCompileSet() throws IOException {
        Task task = project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        String resPath = task.getIntermediatePath(TiecodeAppProject.TARGET_DIR_RES);
        File resDir = new File(resPath);
        Set<String> set = scanResFiles(resDir);
        return set;
    }
}
