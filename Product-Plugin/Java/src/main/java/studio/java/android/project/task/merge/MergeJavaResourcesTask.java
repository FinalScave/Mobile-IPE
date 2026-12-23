package studio.java.android.project.task.merge;

import android.util.ArrayMap;

import androidx.collection.ArraySet;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Logger;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import studio.java.android.project.task.AndroidTask;
import studio.java.api.project.dependency.DependencyVisitor2;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.dependency.ProjectDependency;
import studio.java.api.project.dependency.ResolvableDependency;

/**
 * 合并Java resources任务
 *
 * @author Scave
 */
public class MergeJavaResourcesTask extends AndroidTask {
    public final static String ID = "mergeJavaResources";
    public final static String NAME = "合并Java资源文件";
    public final static String RESOURCES_JAR = "resources.jar";

    private File mergedFile;
    private Set<File> jarFiles;
    private Map<File, String> projectResourcesMap;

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
        this.mergedFile = new File(getIntermediatePath(RESOURCES_JAR));
        this.jarFiles = scanJarFiles();
        File resourceDir = this.project.getResourceDir();
        if (resourceDir.exists()) {
            this.projectResourcesMap = scanResourcesFiles(resourceDir, resourceDir.getPath());
        }
        if (projectResourcesMap == null && jarFiles.isEmpty()) {
            setState(TaskState.NO_SOURCE);
            return;
        }
        if (projectResourcesMap != null) {
            for (File file : projectResourcesMap.keySet()) {
                if (file.lastModified() > mergedFile.lastModified()) {
                    setState(TaskState.PREPARE);
                    return;
                }
            }
        }
        for (File jarFile : jarFiles) {
            if (jarFile.lastModified() > mergedFile.lastModified()) {
                setState(TaskState.PREPARE);
                return;
            }
        }
        setState(TaskState.UP_TO_DATE);
    }

    @Override
    public void execute() throws TaskInterruptError {
        try {
            FileUtils.delete(mergedFile);
            mergedFile.createNewFile();
            Set<String> entryNameSet = new ArraySet<>();
            JarOutputStream jarStream = new JarOutputStream(new FileOutputStream(mergedFile));
            if (projectResourcesMap != null) {
                for (Map.Entry<File, String> entry : projectResourcesMap.entrySet()) {
                    File file = entry.getKey();
                    String name = entry.getValue();
                    if (entryNameSet.contains(name)) {
                        continue;
                    } else {
                        entryNameSet.add(name);
                    }
                    byte[] data = FileUtils.readFileBytes(file);
                    JarEntry jarEntry = new JarEntry(name);
                    jarEntry.setMethod(ZipEntry.DEFLATED);
                    jarEntry.setCompressedSize(-1);
                    jarStream.putNextEntry(jarEntry);
                    jarStream.write(data);
                    jarStream.flush();
                }
            }
            for (File jarFile : jarFiles) {
                ZipFile zipFile = new ZipFile(jarFile);
                Enumeration<? extends ZipEntry> entries = zipFile.entries();
                byte[] bytes = new byte[1024];
                while (entries.hasMoreElements()) {
                    ZipEntry resEntry = entries.nextElement();
                    String entryName = resEntry.getName();
                    if (entryNameSet.contains(entryName)) {
                        continue;
                    } else {
                        entryNameSet.add(entryName);
                    }
                    if (!resEntry.isDirectory()
                            && !entryName.endsWith(".class")
                            && !entryName.endsWith(".SF")
                            && !entryName.endsWith(".MF")) {
                        ZipEntry newEntry = new ZipEntry(entryName);
                        newEntry.setCompressedSize(-1);
                        InputStream is = zipFile.getInputStream(resEntry);
                        jarStream.putNextEntry(newEntry);
                        while (true) {
                            int read = is.read(bytes);
                            if (read == -1) {
                                break;
                            }
                            jarStream.write(bytes, 0, read);
                        }
                        jarStream.flush();
                        is.close();
                    }
                }
                zipFile.close();
            }
            jarStream.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Set<File> scanJarFiles() {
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
                    if (jarFile.exists()) {
                        result.add(jarFile);
                    }
                }
            }

            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                for (LibraryFile libraryFile : dependency.getLibraryFiles()) {
                    File jarFile = libraryFile.getJarFile();
                    if (jarFile.exists()) {
                        result.add(jarFile);
                    }
                }
                dependency.getProject().getDependencyHandler().accept(this);
            }
        });
        return result;
    }

    private Map<File, String> scanResourcesFiles(File file, String relative) {
        Map<File, String> result = new ArrayMap<>();
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    result.putAll(scanResourcesFiles(child, relative));
                }
            }
        } else {
            String filePath = file.getPath();
            String shortPath = filePath.substring(relative.length() + 1);
            if (mergedFile.exists()) {
                if (file.lastModified() > mergedFile.lastModified()) {
                    result.put(file, shortPath);
                }
            } else {
                result.put(file, shortPath);
            }
        }
        return result;
    }
}
