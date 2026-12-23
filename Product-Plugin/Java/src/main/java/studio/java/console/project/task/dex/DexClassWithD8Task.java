package studio.java.console.project.task.dex;

import android.annotation.SuppressLint;

import com.android.tools.r8.CompilationFailedException;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Logger;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import studio.java.R;
import studio.java.api.project.dependency.DependencyVisitor2;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.dependency.ProjectDependency;
import studio.java.api.project.dependency.ResolvableDependency;
import studio.java.base.util.ContextLocal;
import studio.java.console.project.JavaConsoleProject;
import studio.java.console.project.task.compile.CompileWithJavacTask;

@SuppressLint("NewApi")
public class DexClassWithD8Task extends D8Task {

    public final static String ID = "dexClass";

    private JavaConsoleProject project;
    private File classDir;
    private Set<File> compileSet;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return ContextLocal.currentContext().getString(R.string.java_task_dex_class);
    }

    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
        this.project = (JavaConsoleProject) project;
        Task javacTask = this.project.getTasks().getTask(CompileWithJavacTask.ID);
        String classPath = javacTask.getIntermediatePath();
        this.classDir = new File(classPath);
        this.compileSet = scanShouldCompileSet();
        if (compileSet.isEmpty()) {
            setState(TaskState.UP_TO_DATE);
        } else {
            setState(TaskState.PREPARE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        Task task = project.getTasks().getTask(CompileWithJavacTask.ID);
        String classPath = task.getIntermediatePath();
        List<Path> classPaths = new ArrayList<>();
        classPaths.add(Paths.get(classPath));
        project.getDependencyHandler().accept(new DependencyVisitor2() {
            @Override
            public void visitResolvableDependency(ResolvableDependency dependency) {
                Set<LibraryFile> libraryFiles = dependency.getLibraryFiles();
                if (libraryFiles == null) {
                    return;
                }
                List<Path> paths = libraryFiles.stream()
                        .map(libraryFile -> libraryFile.getJarFile().toPath())
                        .collect(Collectors.toList());
                classPaths.addAll(paths);
            }

            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                dependency.getProject().getDependencyHandler().accept(this);
            }
        });
        List<Path> programPaths = compileSet.stream().map(File::toPath).collect(Collectors.toList());
        try {
            dexPerClassFile(classPaths, programPaths, Paths.get(getIntermediatePath()));
        } catch (CompilationFailedException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private Set<File> scanShouldCompileSet() {
        Set<File> result = new HashSet<>();
        result.addAll(getClassFiles(classDir, classDir.getPath()));
        return result;
    }

    private List<File> getClassFiles(File file, String relative) {
        List<File> result = new LinkedList<>();
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    result.addAll(getClassFiles(child, relative));
                }
            }
        } else if (file.getName().endsWith(".class")) {
            String filePath = file.getPath();
            String shortPath = filePath.substring(relative.length());
            shortPath = shortPath.replace(".class", ".dex");
            File compiledFile = new File(getIntermediatePath(), shortPath);
            if (compiledFile.exists()) {
                if (file.lastModified() > compiledFile.lastModified()) {
                    result.add(file);
                }
            } else {
                result.add(file);
            }
        }
        return result;
    }
}