package studio.java.android.project.task.dex;

import android.annotation.SuppressLint;
import android.util.ArraySet;

import com.android.tools.r8.CompilationFailedException;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.DefaultTaskExecutor;
import com.rapid.api.project.task.ExecutorResult;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.TaskExecutor;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Logger;
import com.rapid.util.crypto.SecurityUtils;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import studio.java.api.project.JavaProject;
import studio.java.api.project.dependency.DependencyScope;
import studio.java.api.project.dependency.DependencyVisitor2;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.dependency.ProjectDependency;
import studio.java.api.project.dependency.ResolvableDependency;

@SuppressLint("NewApi")
public class DexJarWithD8Task extends D8Task {

    public final static String ID = "dexJar";
    public final static String NAME = "编译Jar到Dex(D8)";

    private Set<File> jarFiles;
    private Set<File> jarLibraryFiles; //compile only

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
            Task task = dependsProject.getTasks().getTask(DexJarWithD8Task.ID);
            TaskExecutor executor = new DefaultTaskExecutor(dependsProject, logger);
            executor.setProjectVariant(variant);
            if (executor.executeSync(task) != ExecutorResult.SUCCESS) {
                throw new RuntimeException("Dependency project '"
                        + dependsProject.getName() + "' DexJar failed");
            }
        }
         */
        this.jarFiles = scanShouldDexJarFiles();
        if (jarFiles.isEmpty()) {
            setState(TaskState.UP_TO_DATE);
        } else {
            setState(TaskState.PREPARE);
        }
        this.jarLibraryFiles = scanCompileOnlyJarFiles();
    }

    @Override
    public void execute() throws TaskInterruptError {
        List<Path> classPaths = jarFiles.stream().map(File::toPath).collect(Collectors.toList());
        List<Path> libraryPaths = jarLibraryFiles.stream().map(File::toPath).collect(Collectors.toList());
        for (File jarFile : jarFiles) {
            List<Path> programPaths = Collections.singletonList(jarFile.toPath());
            String outputDirName = SecurityUtils.getPathAndTimeMD5(jarFile);
            try {
                dex(classPaths, programPaths, libraryPaths, Paths.get(getIntermediatePath(outputDirName)));
            } catch (CompilationFailedException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
        }
    }

    private Set<File> scanCompileOnlyJarFiles() {
        Set<File> result = new ArraySet<>();
        project.getDependencyHandler().accept(new DependencyVisitor2() {
            @Override
            public void visitResolvableDependency(ResolvableDependency dependency) {
                if (dependency.getScope() == DependencyScope.RUNTIME
                        || dependency.getScope() == DependencyScope.TEST) {
                    return;
                }
                Set<LibraryFile> libraryFiles = dependency.getLibraryFiles();
                if (libraryFiles == null) {
                    return;
                }
                for (LibraryFile libraryFile : libraryFiles) {
                    File jarFile = libraryFile.getJarFile();
                    String outDirName = SecurityUtils.getPathAndTimeMD5(jarFile);
                    File jarDexOutDir = new File(getIntermediatePath(), outDirName);
                    if (!jarDexOutDir.exists()) {
                        result.add(jarFile);
                    }
                }
            }

            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                dependency.getProject().getDependencyHandler().accept(this);
            }
        });
        return result;
    }

    private Set<File> scanShouldDexJarFiles() {
        Set<File> result = new ArraySet<>();
        project.getDependencyHandler().accept(new DependencyVisitor2() {

            @Override
            public void visitResolvableDependency(ResolvableDependency dependency) {
                if (dependency.getScope() == DependencyScope.COMPILE_ONLY
                        || dependency.getScope() == DependencyScope.RUNTIME
                        || dependency.getScope() == DependencyScope.TEST) {
                    return;
                }
                Set<LibraryFile> libraryFiles = dependency.getLibraryFiles();
                if (libraryFiles == null) {
                    return;
                }
                for (LibraryFile libraryFile : libraryFiles) {
                    File jarFile = libraryFile.getJarFile();
                    String outDirName = SecurityUtils.getPathAndTimeMD5(jarFile);
                    File jarDexOutDir = new File(getIntermediatePath(), outDirName);
                    if (!jarDexOutDir.exists()) {
                        result.add(jarFile);
                    }
                }
            }

            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                // Dex化 ProjectDependency 编译后的产出文件
                for (LibraryFile libraryFile : dependency.getLibraryFiles()) {
                    File jarFile = libraryFile.getJarFile();
                    String outDirName = SecurityUtils.getPathAndTimeMD5(jarFile);
                    File jarDexOutDir = new File(getIntermediatePath(), outDirName);
                    if (!jarDexOutDir.exists()) {
                        result.add(jarFile);
                    }
                }
                // ProjectDependency 所依赖的库由其自己编译
//                dependency.getProject().getDependencyHandler().accept(this);
            }
        });
        return result;
    }
}