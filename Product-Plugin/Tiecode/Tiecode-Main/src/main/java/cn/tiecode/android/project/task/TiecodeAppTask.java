package cn.tiecode.android.project.task;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.project.task.Task;

import java.io.File;
import java.util.LinkedList;
import java.util.List;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.project.task.compile.AndroidCompileWithTiecodecTask;
import cn.tiecode.android.project.task.process.ProcessAarTask;
import cn.tiecode.compiler.platform.android.AndroidLib;
import cn.tiecode.compiler.platform.android.AndroidOutput;
import cn.tiecode.foundation.task.TiecodeTask;

public abstract class TiecodeAppTask extends TiecodeTask<TiecodeAppProject> {
    public TiecodeAppTask(ToolchainService tools) {
        super(tools);
    }

    public interface OnFileWalkListener {
        void onProcess(File jarFile);
    }

    public void walkJars(OnFileWalkListener listener) {
        AndroidCompileWithTiecodecTask task = (AndroidCompileWithTiecodecTask) project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        AndroidOutput output = task.getOutput();
        Task processLibraryTask = project.getTasks().getTask(ProcessAarTask.ID);
        for (AndroidLib libFile : output.libs) {
            if (libFile.compileOnly) continue;
            File file = libFile.file;
            if (file.getName().endsWith("jar")) {
                listener.onProcess(file);
            } else {
                //处理aar
                String cacheName = CacheName.get(file.getPath());
                String aarDirPath = processLibraryTask.getIntermediatePath(cacheName);
                List<File> jarPaths = scanJarFilesInDir(new File(aarDirPath));
                for (File jarFile : jarPaths) {
                    listener.onProcess(jarFile);
                }
            }
        }
    }

    private static List<File> scanJarFilesInDir(File aarDir) {
        List<File> result = new LinkedList<>();
        for (File file : aarDir.listFiles()) {
            if (file.getName().endsWith(".jar")) {
                result.add(file);
            }
        }
        return result;
    }
}
