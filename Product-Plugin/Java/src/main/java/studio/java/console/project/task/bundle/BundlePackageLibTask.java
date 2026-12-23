package studio.java.console.project.task.bundle;

import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;

import studio.java.R;
import studio.java.base.util.ContextLocal;
import studio.java.console.project.task.compile.CompileWithJavacTask;
import studio.java.console.project.task.JavaConsoleTask;

public class BundlePackageLibTask extends JavaConsoleTask {
    public final static String ID = "bundlePackageLib";
    public final static String BUNDLE_NAME = "lib.jar";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return ContextLocal.currentContext().getString(R.string.java_task_bundle_lib);
    }

    @Override
    public void execute() throws TaskInterruptError {
        try {
            String bundlePath = getIntermediatePath(BUNDLE_NAME);
            Manifest manifest = new Manifest();
            Attributes attributes = manifest.getMainAttributes();
            attributes.put(Attributes.Name.EXTENSION_NAME, "2023 - Qiplat Library Jar");
            attributes.put(Attributes.Name.MANIFEST_VERSION, "1.0");
            FileOutputStream fileStream = new FileOutputStream(bundlePath);
            JarOutputStream jarStream = new JarOutputStream(fileStream, manifest);
            writeClasses(jarStream);
            jarStream.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void writeClasses(JarOutputStream jarStream) throws IOException {
        Task javacTask = project.getTasks().getTask(CompileWithJavacTask.ID);
        String classPath = javacTask.getIntermediatePath();
        File classResultDir = new File(classPath);
        writeClass(classResultDir, classResultDir, jarStream);
    }
    private void writeClass(File classDir, File entryFile, JarOutputStream jarStream) throws IOException {
        if (entryFile.isDirectory()) {
            File[] children = entryFile.listFiles();
            if (children != null) {
                for (File child : children) {
                    writeClass(classDir, child, jarStream);
                }
            }
        } else {
            String name = FileUtils.relativePathNoSep(entryFile, classDir);
            JarEntry entry = new JarEntry(name);
            jarStream.putNextEntry(entry);
            byte[] bytes = FileUtils.readFileBytes(entryFile);
            jarStream.write(bytes);
            jarStream.closeEntry();
        }
    }
}
