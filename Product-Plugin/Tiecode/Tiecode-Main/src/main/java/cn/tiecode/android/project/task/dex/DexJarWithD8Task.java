package cn.tiecode.android.project.task.dex;

import android.os.Build;

import androidx.annotation.RequiresApi;
import androidx.collection.ArraySet;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.TaskSyncThreadPool;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.sdk.AndroidSdk;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import cn.tiecode.android.project.task.CacheName;
import cn.tiecode.android.project.task.compile.AndroidCompileWithTiecodecTask;
import cn.tiecode.android.project.task.process.ProcessAarTask;
import cn.tiecode.compiler.platform.android.AndroidLib;
import cn.tiecode.compiler.platform.android.AndroidOutput;
import cn.tiecode.foundation.task.DependOnTasks;

@DependOnTasks({
        AndroidCompileWithTiecodecTask.class,
        ProcessAarTask.class
})
@RequiresApi(api = Build.VERSION_CODES.O)
public class DexJarWithD8Task extends D8Task {
    public final static String ID = "dexJarWithD8";
    public final static String NAME = "编译Jar到DEX";
    private Set<Path> needDexJarPaths;
    private Set<Path> classPaths = new ArraySet<>();
    private Set<Path> libraryPaths = new ArraySet<>();

    public DexJarWithD8Task(ToolchainService tools) {
        super(tools);
    }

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
        classPaths.clear();
        libraryPaths.clear();
        this.needDexJarPaths = scanJarPaths();
        if (needDexJarPaths == null) {
            setState(TaskState.NO_SOURCE);
        } else if (needDexJarPaths.isEmpty()) {
            setState(TaskState.UP_TO_DATE);
        } else {
            setState(TaskState.PREPARE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        AndroidSdk androidSdk = getTool(Tool.ANDROID_SDK);
        tools.checkToolAndInstall(androidSdk, () -> logger.info("安装Android SDK..."));

        TaskSyncThreadPool pool = project.getTaskExecutor().getSyncThreadPool();
        for (Path jarPath : needDexJarPaths) {
            String cacheName = CacheName.get(jarPath.toString());
            String outputPath = getIntermediatePath(cacheName);
            Set<Path> excludeSelfClassPaths = new ArraySet<>(classPaths);
            Set<Path> excludeSelfLibPaths = new ArraySet<>(libraryPaths);
            excludeSelfClassPaths.remove(jarPath);
            excludeSelfLibPaths.remove(jarPath);
            pool.submit(() -> dex(
                    Collections.singletonList(jarPath), excludeSelfLibPaths, excludeSelfClassPaths,
                    Paths.get(outputPath)
            ));
        }
        if (!pool.executeAll(logger)) {
            throw new RuntimeException("Compilation failed!");
        }
    }

    private Set<Path> scanJarPaths() {
        AndroidCompileWithTiecodecTask task =
                (AndroidCompileWithTiecodecTask) project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        AndroidOutput output = task.getOutput();
        if (output.libs.length == 0) {
            return null;
        }
        Task processLibraryTask = project.getTasks().getTask(ProcessAarTask.ID);
        Set<Path> result = new ArraySet<>();
        for (AndroidLib libFile : output.libs) {
            File file = libFile.file;
            if (file.getName().endsWith("jar")) {
                if (libFile.compileOnly) {
                    classPaths.add(file.toPath());
                } else {
                    libraryPaths.add(file.toPath());
                }
                String outDirName = CacheName.get(file.getPath());
                if (new File(getIntermediatePath(), outDirName).exists()) {
                    continue;
                }
                result.add(file.toPath());
            } else {
                //处理aar
                String cacheName = CacheName.get(file.getPath());
                String aarDirPath = processLibraryTask.getIntermediatePath(cacheName);
                List<File> jarPaths = scanJarFilesInDir(new File(aarDirPath));
                for (File jarFile : jarPaths) {
                    if (libFile.compileOnly) {
                        classPaths.add(file.toPath());
                    } else {
                        libraryPaths.add(file.toPath());
                    }
                    String outDirName = CacheName.get(jarFile.getPath());
                    if (new File(getIntermediatePath(), outDirName).exists()) {
                        continue;
                    }
                    result.add(jarFile.toPath());
                }
            }
        }
        return result;
    }
}
