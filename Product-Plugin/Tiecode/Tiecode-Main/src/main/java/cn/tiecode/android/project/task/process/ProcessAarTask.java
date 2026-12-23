package cn.tiecode.android.project.task.process;

import androidx.collection.ArraySet;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.annotation.TaskOutput;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.util.file.FileUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.project.task.CacheName;
import cn.tiecode.android.project.task.TiecodeAppTask;
import cn.tiecode.android.project.task.compile.AndroidCompileWithTiecodecTask;
import cn.tiecode.compiler.platform.android.AndroidLib;
import cn.tiecode.compiler.platform.android.AndroidOutput;
import cn.tiecode.foundation.task.DependOnTasks;

@DependOnTasks({
        AndroidCompileWithTiecodecTask.class,
})
public class ProcessAarTask extends TiecodeAppTask {
    public final static String ID = "processAar";
    public final static String NAME = "解析依赖库";
    //    private static final Pattern packagePattern = Pattern.compile("\\s*(package)\\s*(=)\\s*(\")([a-zA-Z0-9.]+)(\")");
    private static final Pattern packagePattern = Pattern.compile("\\bpackage\\s*=\\s*\"([a-zA-Z0-9.]+)\"");
    @TaskOutput
    private Set<String> extraRPackages = new ArraySet<>();


    public ProcessAarTask(ToolchainService tools) {
        super(tools);
    }

    @TaskOutput
    public Set<String> getExtraRPackages() {
        return extraRPackages;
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
    }

    @Override
    public void execute() throws TaskInterruptError {
        AndroidCompileWithTiecodecTask task =
                (AndroidCompileWithTiecodecTask) project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        String jniLibPath = task.getIntermediatePath(TiecodeAppProject.TARGET_DIR_JNI_LIBS);
        File targetJniDir = new File(jniLibPath);
        AndroidOutput output = task.getOutput();
        for (AndroidLib lib : output.libs) {
            File libFile = lib.file;
            if (libFile.getName().endsWith(".aar")) {
                try {
                    processAar(lib, targetJniDir);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    private void processAar(AndroidLib lib, File targetJniDir) throws IOException {
        String intermediatePath = getIntermediatePath();
        File libFile = lib.file;
        String id = CacheName.get(libFile.getPath());
        File aarExtractDir = new File(intermediatePath, id);
        if (!aarExtractDir.exists()) {
            extractAAR(libFile, aarExtractDir);
        }
        File jniDir = new File(aarExtractDir, "jni");
        if (jniDir.exists()) {
            FileUtils.copyDir(jniDir, targetJniDir);
        }
        File jniLibsDir = new File(aarExtractDir, "jniLibs");
        if (jniLibsDir.exists()) {
            FileUtils.copyDir(jniLibsDir, targetJniDir);
        }
        //获取aar res资源包名
        File manifestFile = new File(aarExtractDir, "AndroidManifest.xml");
        String rPackage = getRPackage(manifestFile);
        extraRPackages.add(rPackage);
    }

    private static List<File> extractAAR(File aarFile, File extractDir) throws IOException {
        List<File> libFiles = new ArrayList<>();
        ZipFile zipFile = new ZipFile(aarFile);
        Enumeration<?> entries = zipFile.entries();
        byte[] bytes = new byte[1024];
        if (extractDir.mkdirs()) {
            while (entries.hasMoreElements()) {
                ZipEntry zipEntry = (ZipEntry) entries.nextElement();
                File file = new File(extractDir, zipEntry.getName());
                if (zipEntry.isDirectory()) {
                    file.mkdirs();
                } else {
                    if (file.getParentFile() != null && !file.getParentFile().exists()) {
                        file.getParentFile().mkdirs();
                    }
                    InputStream is = zipFile.getInputStream(zipEntry);
                    FileOutputStream fos = new FileOutputStream(file);
                    while (true) {
                        int read = is.read(bytes);
                        if (read == -1) {
                            break;
                        }
                        fos.write(bytes, 0, read);
                    }
                    is.close();
                    fos.close();
                }
            }
            zipFile.close();
            File[] files = extractDir.listFiles();
            if (files == null) {
                return Collections.emptyList();
            }
            for (File file : files) {
                String name = file.getName();
                if (name.endsWith(".jar")) {
                    if ("classes.jar".equals(name)) {
                        File renameFile = new File(extractDir, aarFile.getName() + ".jar");
                        file.renameTo(renameFile);
                        libFiles.add(renameFile);
                        FileUtils.delete(file);
                    } else {
                        libFiles.add(file);
                    }
                }
            }
        }
        return libFiles;
    }

    private String getRPackage(File manifestFile) throws IOException {
        if (manifestFile.exists()) {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(manifestFile)));
            String line;
            while ((line = reader.readLine()) != null) {
                Matcher matcher = packagePattern.matcher(line);
                if (matcher.find()) {
                    return matcher.group(1);
                }
            }
        }
        return null;
    }
}
