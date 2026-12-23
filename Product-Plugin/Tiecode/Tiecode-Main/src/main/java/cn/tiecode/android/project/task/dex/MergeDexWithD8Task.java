package cn.tiecode.android.project.task.dex;

import android.os.Build;

import androidx.annotation.RequiresApi;
import androidx.collection.ArraySet;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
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
        ProcessAarTask.class,
        DexAarRClassWithD8Task.class,
        DexClassWithD8Task.class,
        DexJarWithD8Task.class
})
@RequiresApi(api = Build.VERSION_CODES.O)
public class MergeDexWithD8Task extends D8Task {
    public final static String ID = "mergeDexWithD8";
    public final static String NAME = "合并DEX文件";

    public MergeDexWithD8Task(ToolchainService tools) {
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
    public void execute() throws TaskInterruptError {
        FileUtils.deleteChildren(new File(getIntermediatePath()));
        Set<Path> classDexPaths = scanClassDexPaths();
        Set<Path> aarRClassDexPaths = scanAarRClassDexPaths();
        try {
            Set<Path> jarDexPaths = scanJarDexPaths();
            if (variant.isDebug()) {
                // debug模式不走合并dex逻辑，而是直接拷贝dex，利用Android本身的multi-dex特性
                int dexCounter = 1;
                for (Path classDexPath : classDexPaths) {
                    if (dexCounter == 1) {
                        FileUtils.copyFile(classDexPath.toFile(), new File(getIntermediatePath("classes.dex")));
                    } else {
                        String dexName = "classes" + dexCounter + ".dex";
                        FileUtils.copyFile(classDexPath.toFile(), new File(getIntermediatePath(dexName)));
                    }
                    dexCounter++;
                }
                for (Path aarRClassDexPath : aarRClassDexPaths) {
                    String dexName = "classes" + dexCounter + ".dex";
                    FileUtils.copyFile(aarRClassDexPath.toFile(), new File(getIntermediatePath(dexName)));
                    dexCounter++;
                }
                for (Path jarDexPath : jarDexPaths) {
                    String dexName = "classes" + dexCounter + ".dex";
                    FileUtils.copyFile(jarDexPath.toFile(), new File(getIntermediatePath(dexName)));
                    dexCounter++;
                }
            } else {
                classDexPaths.addAll(aarRClassDexPaths);
                classDexPaths.addAll(jarDexPaths);
                dex(classDexPaths, null, null, Paths.get(getIntermediatePath()));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Set<Path> scanClassDexPaths() {
        Set<Path> result = new ArraySet<>();
        String classDexPath = project.getTasks().getTask(DexClassWithD8Task.ID).getIntermediatePath();
        File[] dexFiles = new File(classDexPath).listFiles();
        for (File dexFile : dexFiles) {
            result.add(dexFile.toPath());
        }
        return result;
    }

    private Set<Path> scanAarRClassDexPaths() {
        Set<Path> result = new ArraySet<>();
        String classDexPath = project.getTasks().getTask(DexAarRClassWithD8Task.ID).getIntermediatePath();
        File[] dexFiles = new File(classDexPath).listFiles();
        if (dexFiles != null) {
            for (File dexFile : dexFiles) {
                result.add(dexFile.toPath());
            }
        }
        return result;
    }

    private Set<Path> scanJarDexPaths() throws IOException {
        AndroidCompileWithTiecodecTask task =
                (AndroidCompileWithTiecodecTask) project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        AndroidOutput output = task.getOutput();
        Task processLibraryTask = project.getTasks().getTask(ProcessAarTask.ID);
        String dexJarPath = project.getTasks().getTask(DexJarWithD8Task.ID).getIntermediatePath();
        Set<Path> result = new ArraySet<>();
        for (AndroidLib libFile : output.libs) {
            if (libFile.compileOnly) continue;
            File file = libFile.file;
            if (file.getName().endsWith("jar")) {
                String cacheName = CacheName.get(file.getPath());
                List<Path> dexPaths = scanDexPaths(new File(dexJarPath, cacheName));
                result.addAll(dexPaths);
            } else {
                //处理aar
                String cacheName = CacheName.get(file.getPath());
                String aarDirPath = processLibraryTask.getIntermediatePath(cacheName);
                List<File> jarPaths = scanJarFilesInDir(new File(aarDirPath));
                for (File jarFile : jarPaths) {
                    cacheName = CacheName.get(jarFile.getPath());
                    List<Path> dexPaths = scanDexPaths(new File(dexJarPath, cacheName));
                    result.addAll(dexPaths);
                }
            }
        }
        return result;
    }

}
