package studio.java.console.project.task.build;

import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.util.file.FileUtils;

import org.json.JSONArray;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import studio.java.R;
import studio.java.base.util.ContextLocal;
import studio.java.console.project.task.compile.CompileWithJavacTask;
import studio.java.console.project.task.JavaConsoleTask;
import studio.java.console.project.task.merge.MergeJavaResourcesTask;

public class BuildJvmArtifactTask extends JavaConsoleTask {
    public final static String ID = "buildJvmArtifact";
    public final static String ARTIFACT_NAME = "product.jar";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return ContextLocal.currentContext().getString(R.string.java_task_build_artifact_jvm);
    }

    @Override
    public void execute() throws TaskInterruptError {
        try {
            String artifactPath = getIntermediatePath(ARTIFACT_NAME);
            Manifest manifest = new Manifest();
            Attributes attributes = manifest.getMainAttributes();
            attributes.put(Attributes.Name.EXTENSION_NAME, "2023 - Qiplat Jar Artifact");

            ArrayList<String> launchClasses = new ArrayList<>();
            Task task = project.getTasks().getTask(CompileWithJavacTask.ID);
            String jsonPath = task.getOutputPath(CompileWithJavacTask.LAUNCH_CLASS_JSON);
            String text = FileUtils.readFile(jsonPath);
            JSONArray array = new JSONArray(text);
            for (int i = 0; i < array.length(); i++) {
                String string = array.getString(i);
                launchClasses.add(string);
            }
            project.configModel.launchClasses = launchClasses;
            if (launchClasses.isEmpty()) {
                throw new RuntimeException("No main method found in project!");
            }
            attributes.put(Attributes.Name.MAIN_CLASS, launchClasses.get(0));

            attributes.put(Attributes.Name.MANIFEST_VERSION, "1.0");
            FileOutputStream fileStream = new FileOutputStream(artifactPath);
            JarOutputStream jarStream = new JarOutputStream(fileStream, manifest);
            writeClasses(jarStream);
            writeResources(jarStream);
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

    private void writeResources(JarOutputStream jarStream) throws IOException {
        Task mergeResourcesTask = project.getTasks().getTask(MergeJavaResourcesTask.ID);
        String resourcesJarPath = mergeResourcesTask.getIntermediatePath(MergeJavaResourcesTask.RESOURCES_JAR);
        File jarFile = new File(resourcesJarPath);
        if (!jarFile.exists()) {
            return;
        }
        ZipFile resourcesJarFile = new ZipFile(jarFile);
        Enumeration<? extends ZipEntry> entries = resourcesJarFile.entries();
        byte[] bytes = new byte[1024];
        while (entries.hasMoreElements()) {
            ZipEntry resEntry = entries.nextElement();
            if (!resEntry.isDirectory()) {
                ZipEntry apkEntry = new ZipEntry(resEntry.getName());
                apkEntry.setCompressedSize(-1);
                InputStream is = resourcesJarFile.getInputStream(resEntry);
                jarStream.putNextEntry(apkEntry);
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
        resourcesJarFile.close();
    }
}
