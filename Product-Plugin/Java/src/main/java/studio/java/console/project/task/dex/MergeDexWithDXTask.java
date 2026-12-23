package studio.java.console.project.task.dex;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Logger;
import com.rapid.util.file.FileUtils;
import com.rapid.toolchain.dalvik.dex.Dex;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import studio.java.R;
import studio.java.api.project.dependency.DependencyVisitor2;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.dependency.ProjectDependency;
import studio.java.api.project.dependency.ResolvableDependency;
import studio.java.base.util.ContextLocal;
import studio.java.console.project.JavaConsoleProject;

public class MergeDexWithDXTask extends DexTask {

    public final static String ID = "mergeDex";

    private JavaConsoleProject project;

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
        this.project = (JavaConsoleProject) project;
    }

    @Override
    public void execute() throws TaskInterruptError {
        try {
            List<Dex> dexList = scanAllDex();
            List<Dex> mergedDexList = mergeDex(dexList);
            FileUtils.writeFileBytes(
                    mergedDexList.get(0).getBytes(),
                    new File(getIntermediatePath("classes.dex"))
            );
            int size = mergedDexList.size();
            if (size > 1) {
                for (int i = 1; i < mergedDexList.size(); i++) {
                    FileUtils.writeFileBytes(
                            mergedDexList.get(i).getBytes(),
                            new File(getIntermediatePath("classes" + (i + 1) + ".dex"))
                    );
                }
            }
            dexList.clear();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private List<Dex> scanAllDex() throws IOException {
        Task dexClassTask = project.getTasks().getTask(DexClassWithDXTask.ID);
        Task dexJarTask = project.getTasks().getTask(DexJarWithDXTask.ID);
        File classDexDir = new File(dexClassTask.getIntermediatePath());
        List<Dex> dexList = scanDex(classDexDir);
        project.getDependencyHandler().accept(new DependencyVisitor2() {
            @Override
            public void visitResolvableDependency(ResolvableDependency dependency) {
                Set<LibraryFile> libraryFiles = dependency.getLibraryFiles();
                for (LibraryFile libraryFile : libraryFiles) {
                    File jarFile = libraryFile.getJarFile();
                    String jarDexPath = dexJarTask.getIntermediatePath(jarFile.getName());
                    try {
                        dexList.addAll(scanDex(new File(jarDexPath)));
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                dependency.getProject().getDependencyHandler().accept(this);
            }
        });
        return dexList;
    }

    private List<Dex> scanDex(File file) throws IOException {
        List<Dex> result = new ArrayList<>();
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    result.addAll(scanDex(child));
                }
            }
        } else if (file.getName().endsWith(".dex")) {
            result.add(new Dex(file));
        }
        return result;
    }
}