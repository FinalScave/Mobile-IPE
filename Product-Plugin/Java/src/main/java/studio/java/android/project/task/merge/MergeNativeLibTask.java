package studio.java.android.project.task.merge;

import androidx.collection.ArraySet;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Logger;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import studio.java.android.project.task.AndroidTask;
import studio.java.api.project.dependency.DependencyVisitor2;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.dependency.ProjectDependency;
import studio.java.api.project.dependency.ResolvableDependency;

/**
 * 合并动态链接库任务
 * @author Scave
 */
public class MergeNativeLibTask extends AndroidTask {
    public final static String ID = "mergeNativeLib";
    public final static String NAME = "合并动态链接库";

    private Set<File> jniDirSet;
    private Map<File, String> shouldMergeMap;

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
        this.jniDirSet = scanJniDirs();
        if (jniDirSet.isEmpty()) {
            setState(TaskState.NO_SOURCE);
            return;
        }
        shouldMergeMap = getShouldMergeMap();
        if (shouldMergeMap.isEmpty()) {
            setState(TaskState.UP_TO_DATE);
        } else {
            setState(TaskState.PREPARE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        for (Map.Entry<File, String> entry : shouldMergeMap.entrySet()) {
            try {
                File file = entry.getKey();
                String entryName = entry.getValue();
                FileUtils.copyFile(file, new File(getIntermediatePath(), entryName));
            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
        }
    }

    private Set<File> scanJniDirs() {
        Set<File> result = new ArraySet<>();
        File jniLibsDir = project.getJniLibsDir();
        if (jniLibsDir.exists()) {
            result.add(jniLibsDir);
        }
        project.getDependencyHandler().accept(new DependencyVisitor2() {
            @Override
            public void visitResolvableDependency(ResolvableDependency dependency) {
                Set<LibraryFile> libraryFiles = dependency.getLibraryFiles();
                if (libraryFiles == null) {
                    return;
                }
                for (LibraryFile libraryFile : libraryFiles) {
                    if (libraryFile.isAar()) {
                        File dir = libraryFile.getJniLibsDir();
                        if (dir.exists()) {
                            result.add(dir);
                        }
                    }
                }
            }

            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                for (LibraryFile libraryFile : dependency.getLibraryFiles()) {
                    if (libraryFile.isAar()) {
                        File dir = libraryFile.getJniLibsDir();
                        if (dir.exists()) {
                            result.add(dir);
                        }
                    }
                }
                dependency.getProject().getDependencyHandler().accept(this);
            }
        });
        return result;
    }

    private Map<File, String> getShouldMergeMap() {
        Map<File, String> map = new HashMap<>();
        for (File jniDir : jniDirSet) {
            map.putAll(getShouldMergeMap(jniDir));
        }
        return map;
    }

    private Map<File, String> getShouldMergeMap(File file) {
        Map<File, String> map = new HashMap<>();
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    map.putAll(getShouldMergeMap(child));
                }
            }
        } else if (file.getName().endsWith(".so")) {
            File parent = file.getParentFile();
            if (parent != null) {
                String name = parent.getName() + File.separator + file.getName();
                File soFile = new File(getIntermediatePath(), name);
                if (!soFile.exists() || soFile.lastModified() < file.lastModified()) {
                    map.put(file, name);
                }
            }
        }
        return map;
    }
}
