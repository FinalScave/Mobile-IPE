package cn.tiecode.android.project.task.jar;

import androidx.collection.ArraySet;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.util.file.FileUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import cn.tiecode.android.project.task.CacheName;
import cn.tiecode.android.project.task.TiecodeAppTask;
import cn.tiecode.android.project.task.compile.AndroidCompileWithTiecodecTask;
import cn.tiecode.android.project.task.process.ProcessAarTask;
import cn.tiecode.compiler.platform.android.AndroidLib;
import cn.tiecode.compiler.platform.android.AndroidOutput;
import cn.tiecode.foundation.task.DependOnTasks;

/**
 * 提取jar包资源文件
 * @author Scave
 */
@DependOnTasks({
        AndroidCompileWithTiecodecTask.class,
        ProcessAarTask.class
})
public class ExtractJarResTask extends TiecodeAppTask {

    public final static String ID = "extractJarResource";
    public final static String NAME = "提取依赖库资源文件";
    private Set<File> jarFiles;

    public ExtractJarResTask(ToolchainService tools) {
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
        this.jarFiles = scanNeedExtractJars();
        if (jarFiles == null) {
            setState(TaskState.NO_SOURCE);
        } else if (jarFiles.isEmpty()) {
            setState(TaskState.UP_TO_DATE);
        } else {
            setState(TaskState.PREPARE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        for (File jarFile : jarFiles) {
            try {
                extractJarRes(jarFile);
            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException("提取依赖库资源文件失败");
            }
        }
    }

    private Set<File> scanNeedExtractJars() {
        AndroidCompileWithTiecodecTask task =
                (AndroidCompileWithTiecodecTask) project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        AndroidOutput output = task.getOutput();
        if (output.libs.length == 0) {
            return null;
        }
        Task processLibraryTask = project.getTasks().getTask(ProcessAarTask.ID);
        Set<File> result = new ArraySet<>();
        for (AndroidLib libFile : output.libs) {
            if (libFile.compileOnly) continue;
            File file = libFile.file;
            if (file.getName().endsWith(".jar")) {
                String outDirName = CacheName.get(file.getPath());
                if (new File(getIntermediatePath(), outDirName).exists()) {
                    continue;
                }
                result.add(file);
            } else {
                //处理aar
                String cacheName = CacheName.get(file.getPath());
                String aarDirPath = processLibraryTask.getIntermediatePath(cacheName);
                List<File> jarPaths = scanAarJars(new File(aarDirPath));
                if (jarPaths == null) continue;
                for (File jarFile : jarPaths) {
                    String outDirName = CacheName.get(jarFile.getPath());
                    if (new File(getIntermediatePath(), outDirName).exists()) {
                        continue;
                    }
                    result.add(jarFile);
                }
            }
        }
        return result;
    }

    private List<File> scanAarJars(File aarDir) {
        File[] files = aarDir.listFiles();
        if (files == null) return null;
        List<File> result = new LinkedList<>();
        for (File file : files) {
            if (file.getName().endsWith(".jar")) {
                result.add(file);
            }
        }
        return result;
    }

    private void extractJarRes(File jarFile) throws IOException {
        String outDirName = CacheName.get(jarFile.getPath());
        File jarResDir = new File(getIntermediatePath(), outDirName);
        if (!jarResDir.exists()) {
            jarResDir.mkdirs();
        }
        ZipFile zip = new ZipFile(jarFile);
        Enumeration<? extends ZipEntry> entries = zip.entries();
        while (entries.hasMoreElements()) {
            ZipEntry entry = entries.nextElement();
            if (!entry.isDirectory()) {
                String entryName = entry.getName();
                InputStream is = zip.getInputStream(entry);
                if (!entryName.endsWith(".class") && !entryName.endsWith(".MF") && !entryName.endsWith(".SF")) {
                    writeJarResource(is, outDirName, entryName);
                }
            }
        }
        zip.close();
    }

    /**
     * 将jar包中附加资源写出
     * @param inStream 数据输入流
     * @param outDirName 输出路径
     * @throws IOException IO异常
     */
    private void writeJarResource(InputStream inStream, String outDirName, String entryName) throws IOException {
        File file = new File(getIntermediatePath(),
                outDirName + File.separator + entryName);
        FileUtils.ensureParentDir(file);
        ByteArrayOutputStream outStream = new ByteArrayOutputStream();
        FileOutputStream fileStream = new FileOutputStream(file);
        byte[] bytes = new byte[2048];
        int len;
        while ((len = inStream.read(bytes)) != -1) {
            outStream.write(bytes, 0, len);
        }
        outStream.writeTo(fileStream);
        inStream.close();
        outStream.close();
        fileStream.close();
    }
}