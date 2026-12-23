package studio.java.console.project.task.dex;

import android.annotation.SuppressLint;
import android.util.ArraySet;

import com.android.tools.r8.CompilationFailedException;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.Task;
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

import studio.java.R;
import studio.java.api.project.JavaProject;
import studio.java.api.project.dependency.DependencyVisitor2;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.dependency.ProjectDependency;
import studio.java.api.project.dependency.ResolvableDependency;
import studio.java.base.util.ContextLocal;
import studio.java.console.project.JavaConsoleProject;
import studio.java.console.project.task.bundle.BundlePackageLibTask;

@SuppressLint("NewApi")
public class DexJarWithD8Task extends D8Task {

    public final static String ID = "dexJar";

    private JavaConsoleProject project;
    private Set<File> jarFiles;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return ContextLocal.currentContext().getString(R.string.java_task_dex_jar);
    }

    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
        this.project = (JavaConsoleProject) project;
        this.jarFiles = scanShouldDexJarFiles();
        if (jarFiles.isEmpty()) {
            setState(TaskState.UP_TO_DATE);
        } else {
            setState(TaskState.PREPARE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        List<Path> jarPaths = jarFiles.stream().map(File::toPath).collect(Collectors.toList());
        for (File jarFile : jarFiles) {
            List<Path> programPaths = Collections.singletonList(jarFile.toPath());
            String outputDirName = SecurityUtils.getPathAndTimeMD5(jarFile);
            try {
                dex(jarPaths,programPaths, Paths.get(getIntermediatePath(outputDirName)));
            } catch (CompilationFailedException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
        }
    }

    private Set<File> scanShouldDexJarFiles() {
        Set<File> result = new ArraySet<>();
        project.getDependencyHandler().accept(new DependencyVisitor2() {
            @Override
            public void visitResolvableDependency(ResolvableDependency dependency) {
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
                JavaProject dependsProject = dependency.getProject();
                Task task = dependsProject.getTasks().getTask(BundlePackageLibTask.ID);
                String bundlePath = task.getIntermediatePath(BundlePackageLibTask.BUNDLE_NAME);
                File libFile = new File(bundlePath);
                if (!new File(getIntermediatePath(SecurityUtils.getPathAndTimeMD5(libFile))).exists()) {
                    result.add(libFile);
                }
            }
        });
        return result;
    }
}