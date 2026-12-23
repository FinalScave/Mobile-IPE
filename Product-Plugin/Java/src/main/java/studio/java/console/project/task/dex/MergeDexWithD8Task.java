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
import java.util.Arrays;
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
import studio.java.console.project.task.bundle.BundlePackageLibTask;

@SuppressLint("NewApi")
public class MergeDexWithD8Task extends D8Task {

    public final static String ID = "mergeDex";

    Set<File> classDexFiles;
    Set<File> jarDexFiles;
    private boolean modified;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return ContextLocal.currentContext().getString(R.string.java_task_dex_merge);
    }

    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
        this.modified = false;
        this.classDexFiles = scanClassDexFiles();
        this.jarDexFiles = scanJarDexFiles();
        if (modified) {
            setState(TaskState.PREPARE);
        } else {
            setState(TaskState.UP_TO_DATE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        List<Path> dexPaths = classDexFiles.stream().map(File::toPath).collect(Collectors.toList());
        for (File jarDexFile : jarDexFiles) {
            Path path = jarDexFile.toPath();
            dexPaths.add(path);
        }
        try {
            dex(null, dexPaths, Paths.get(getIntermediatePath()));
        } catch (CompilationFailedException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private Set<File> scanClassDexFiles() {
        Set<File> result = new ArraySet<>();
        Task task = project.getTasks().getTask(DexClassWithD8Task.ID);
        String classDexPath = task.getIntermediatePath();
        File dexDir = new File(classDexPath);
        result.addAll(getDexSet(dexDir));
        return result;
    }

    private Set<File> scanJarDexFiles() {
        Set<File> result = new ArraySet<>();
        project.getDependencyHandler().accept(new DependencyVisitor2() {
            @Override
            public void visitResolvableDependency(ResolvableDependency dependency) {
                Set<LibraryFile> libraryFiles = dependency.getLibraryFiles();
                if (libraryFiles == null) {
                    return;
                }
                Task task = project.getTasks().getTask(DexJarWithD8Task.ID);
                String jarDexPath = task.getIntermediatePath();
                for (LibraryFile libraryFile : libraryFiles) {
                    File jarFile = libraryFile.getJarFile();
                    File dexDir = new File(jarDexPath, SecurityUtils.getPathAndTimeMD5(jarFile));
                    result.addAll(getDexSet(dexDir));
                }
            }

            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                JavaProject dependsProject = dependency.getProject();
                Task task = dependsProject.getTasks().getTask(BundlePackageLibTask.ID);
                String bundlePath = task.getIntermediatePath(BundlePackageLibTask.BUNDLE_NAME);
                File bundleFile = new File(bundlePath);
                File dexDir = new File(getIntermediatePath(SecurityUtils.getPathAndTimeMD5(bundleFile)));
                result.addAll(getDexSet(dexDir));
                dependsProject.getDependencyHandler().accept(this);
            }
        });
        return result;
    }

    private Set<File> getDexSet(File dir) {
        Set<File> result = new ArraySet<>();
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    result.addAll(getDexSet(file));
                } else if (file.getName().endsWith(".dex")) {
                    checkModified(file);
                    result.add(file);
                }
            }
        }
        return result;
    }

    private Set<File> mergedFiles;

    private void checkModified(File file) {
        if (mergedFiles == null) {
            File dexDir = new File(getIntermediatePath());
            File[] dexFiles = dexDir.listFiles();
            if (dexFiles == null || dexFiles.length == 0) {
                this.modified = true;
                return;
            }
            mergedFiles = new ArraySet<>();
            mergedFiles.addAll(Arrays.asList(dexFiles));
        }
        for (File mergedFile : mergedFiles) {
            if (mergedFile.lastModified() < file.lastModified()) {
                this.modified = true;
            }
        }
    }
}