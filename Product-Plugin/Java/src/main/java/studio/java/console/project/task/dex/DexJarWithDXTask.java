package studio.java.console.project.task.dex;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Logger;
import com.rapid.util.file.FileUtils;
import com.rapid.toolchain.dalvik.dex.Dex;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import studio.java.R;
import studio.java.api.project.dependency.DependencyVisitor2;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.dependency.ProjectDependency;
import studio.java.api.project.dependency.ResolvableDependency;
import studio.java.base.util.ContextLocal;
import studio.java.console.project.JavaConsoleProject;


public class DexJarWithDXTask extends DexTask {

    public final static String ID = "dexJar";

    private JavaConsoleProject project;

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
    }

    @Override
    public void execute() throws TaskInterruptError {
        try {
            for (File jar : getShouldDexJarFiles()) {
                dexJar(jar);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private Set<File> getShouldDexJarFiles() {
        Set<File> result = new HashSet<>();
        project.getDependencyHandler().accept(new DependencyVisitor2() {
            @Override
            public void visitResolvableDependency(ResolvableDependency dependency) {
                Set<LibraryFile> libraryFiles = dependency.getLibraryFiles();
                for (LibraryFile libraryFile : libraryFiles) {
                    File jarFile = libraryFile.getJarFile();
                    String outDirName = jarFile.getName();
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

    private void dexJar(File jarFile) throws IOException {
        logger.info(String.format("正在为%s创建缓存...", jarFile.getName()));
        String dexOutDirName = jarFile.getName();
        List<Dex> classDexList = new ArrayList<>();
        ZipFile zip = new ZipFile(jarFile);
        Enumeration<? extends ZipEntry> entries = zip.entries();
        while (entries.hasMoreElements()) {
            ZipEntry entry = entries.nextElement();
            if (!entry.isDirectory()) {
                String entryName = entry.getName();
                InputStream is = zip.getInputStream(entry);
                if (entryName.endsWith(".class")) {
                    classDexList.add(classToDex(is, entryName));
                }
            }
        }
        zip.close();
        File jarDexOutDir = new File(getIntermediatePath(dexOutDirName));
        List<Dex> mergedDexList = mergeDex(classDexList);
        int size = mergedDexList.size();
        if (size == 1) {
            FileUtils.writeFileBytes(mergedDexList.get(0).getBytes(),
                    new File(jarDexOutDir, "classes.dex"));
        } else {
            for (int i = 0; i < mergedDexList.size(); i++) {
                FileUtils.writeFileBytes(mergedDexList.get(i).getBytes(),
                        new File(jarDexOutDir, "classes" + (i + 1) + ".dex"));
            }
        }
        classDexList.clear();
    }
}