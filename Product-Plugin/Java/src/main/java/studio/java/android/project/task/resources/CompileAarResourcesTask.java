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
import com.rapid.util.crypto.SecurityUtils;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

import studio.java.api.project.JavaProject;
import studio.java.api.project.dependency.DependencyVisitor2;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.dependency.ProjectDependency;
import studio.java.api.project.dependency.ResolvableDependency;

public class CompileAarResourcesTask extends AAPT2Task {

    public final static String ID = "compileAarResources";
    public final static String NAME = "编译项目依赖资源文件";
    private Set<LibraryFile> aarLibraryFiles;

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
            Task task = dependsProject.getTasks().getTask(CompileAarResourcesTask.ID);
            TaskExecutor executor = new DefaultTaskExecutor(dependsProject, logger);
            executor.setProjectVariant(variant);
            if (executor.executeSync(task) != ExecutorResult.SUCCESS) {
                throw new RuntimeException("Compile dependency project aar resources files failed");
            }
        }
         */

        this.aarLibraryFiles = scanAarLibs();
        if (aarLibraryFiles.isEmpty()) {
            setState(TaskState.UP_TO_DATE);
        } else {
            setState(TaskState.PREPARE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        for (LibraryFile libraryFile : aarLibraryFiles) {
            String compiledName = SecurityUtils.getPathAndTimeMD5(libraryFile.getFile());
            File resDir = libraryFile.getResDir();
            String flatPath = getIntermediatePath(compiledName);
            File flatDir = new File(flatPath);
            if (!flatDir.exists()) {
                flatDir.mkdirs();
            }
            Aapt2 aapt2 = getTool(Tool.AAPT2);
            Aapt2CompileParams params = new Aapt2CompileParams();
            params.options = new String[] { "--no-crunch" };
            params.flatOutputDirPath = flatPath;
            params.sourcePaths = getResFiles(resDir);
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
    }

    /*
    private List<String> genCompileCommands(String flatPath, Set<String> source) {
        List<String> aapt2Commands = new ArrayList<>();
        aapt2Commands.add("compile");
        aapt2Commands.add("--no-crunch");
        aapt2Commands.add("-o");
        aapt2Commands.add(flatPath);
        aapt2Commands.addAll(source);
        return aapt2Commands;
    }
     */


    private Set<LibraryFile> scanAarLibs() {
        Set<LibraryFile> set = new ArraySet<>();
        project.getDependencyHandler().accept(new DependencyVisitor2() {

            @Override
            public void visitResolvableDependency(ResolvableDependency dependency) {
                Set<LibraryFile> libraryFiles = dependency.getLibraryFiles();
                if (libraryFiles == null) {
                    return;
                }
                for (LibraryFile libraryFile : libraryFiles) {
                    if (libraryFile.isAar()) {
                        File aarFile = libraryFile.getFile();
                        String compiledName = SecurityUtils.getPathAndTimeMD5(aarFile);
                        File compiledFile = new File(getIntermediatePath(compiledName));
                        if (libraryFile.getResDir().exists()
                                && (!compiledFile.exists()
                                || compiledFile.lastModified() < aarFile.lastModified())
                        ) {
                            set.add(libraryFile);
                        }
                    }
                }
            }

            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                for (LibraryFile libraryFile : dependency.getLibraryFiles()) {
                    if (libraryFile.isAar()) {
                        File aarFile = libraryFile.getFile();
                        String compiledName = SecurityUtils.getPathAndTimeMD5(aarFile);
                        File compiledFile = new File(getIntermediatePath(compiledName));
                        if (libraryFile.getResDir().exists()
                                && (!compiledFile.exists()
                                || compiledFile.lastModified() < aarFile.lastModified())
                        ) {
                            set.add(libraryFile);
                        }
                    }
                }
            }
        });
        return set;
    }

    private Set<String> getResFiles(File file) {
        Set<String> set = new HashSet<>();
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    set.addAll(getResFiles(child));
                }
            }
        } else {
            set.add(file.getPath());
        }
        return set;
    }
}
