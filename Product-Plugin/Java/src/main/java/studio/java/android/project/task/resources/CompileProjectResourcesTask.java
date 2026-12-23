package studio.java.android.project.task.resources;

import androidx.collection.ArraySet;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.DefaultTaskExecutor;
import com.rapid.api.project.task.ExecutorResult;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.TaskExecutor;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.aapt.Aapt2;
import com.rapid.api.project.toolchain.android.aapt.Aapt2CompileParams;

import java.io.File;
import java.util.Set;

import studio.java.api.project.JavaProject;
import studio.java.api.project.dependency.ProjectDependency;

public class CompileProjectResourcesTask extends AAPT2Task {

    public final static String ID = "compileProjectResources";
    public final static String NAME = "编译项目资源文件";
    private Set<String> compileSet;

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
        //先构建依赖项目
        /*
        Set<ProjectDependency> projectDependencies = this.project.getDependencyHandler().getProjectDependencies();
        for (ProjectDependency dependency : projectDependencies) {
            JavaProject dependsProject = dependency.getProject();
            Task task = dependsProject.getTasks().getTask(CompileProjectResourcesTask.ID);
            TaskExecutor executor = new DefaultTaskExecutor(dependsProject, logger);
            executor.setProjectVariant(variant);
            if (executor.executeSync(task) != ExecutorResult.SUCCESS) {
                throw new RuntimeException("Compile dependency project resources files failed");
            }
        }
         */

        this.compileSet = scanCompileSet();
        if (compileSet.isEmpty()) {
            setState(TaskState.UP_TO_DATE);
        } else {
            setState(TaskState.PREPARE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        Aapt2 aapt2 = getTool(Tool.AAPT2);
        Aapt2CompileParams params = new Aapt2CompileParams();

        params.flatOutputDirPath = getIntermediatePath();
        params.options = new String[] { "--no-crunch" };
        params.sourcePaths = compileSet;
        aapt2.compile(params, (logLevel, line) -> {
            switch (logLevel) {
                case INFO:
                    logger.info(line);
                    break;
                case WARNING:
                    logger.warning(line);
                    break;
                default:
                    logger.error(line);
                    break;
            }
        });
    }

    /*
    private List<String> genCompileCommands() {
        List<String> aapt2Commands = new ArrayList<>();
        aapt2Commands.add("compile");
        aapt2Commands.add("--no-crunch");
        aapt2Commands.add("-o");
        aapt2Commands.add(getIntermediatePath());
        aapt2Commands.addAll(compileSet);
        return aapt2Commands;
    }
     */

    private Set<String> scanCompileSet() {
        Set<String> set = new ArraySet<>();
        File androidResDir = project.getAndroidResDir();
        set.addAll(getResFiles(androidResDir));
        return set;
    }

    private Set<String> getResFiles(File file) {
        Set<String> set = new ArraySet<>();
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    set.addAll(getResFiles(child));
                }
            }
        } else if (file.isFile()) {
            String parentName = file.getParentFile().getName();
            File compiledFile;
            if (parentName.startsWith("values")) {
                String compiledName = parentName + "_" + file.getName().replace(".xml", ".arsc.flat");
                String compiledPath = getIntermediatePath(compiledName);
                compiledFile = new File(compiledPath);
            } else {
                String compiledName = parentName + "_" + file.getName() + ".flat";
                String compiledPath = getIntermediatePath(compiledName);
                compiledFile = new File(compiledPath);
            }
            if (!compiledFile.exists() || compiledFile.lastModified() < file.lastModified()) {
                set.add(file.getPath());
            }
        }
        return set;
    }
}
