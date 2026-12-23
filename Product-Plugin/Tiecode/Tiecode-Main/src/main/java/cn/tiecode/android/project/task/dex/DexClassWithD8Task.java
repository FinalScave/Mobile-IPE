package cn.tiecode.android.project.task.dex;

import android.util.ArraySet;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import cn.tiecode.android.project.task.CacheName;
import cn.tiecode.android.project.task.compile.AndroidCompileWithTiecodecTask;
import cn.tiecode.android.project.task.compile.CompileWithJavacTask;
import cn.tiecode.android.project.task.process.ProcessAarTask;
import cn.tiecode.android.project.task.resources.LinkAppResourcesTask;
import cn.tiecode.compiler.platform.android.AndroidLib;
import cn.tiecode.compiler.platform.android.AndroidOutput;
import cn.tiecode.foundation.task.DependOnTasks;

@DependOnTasks({
        AndroidCompileWithTiecodecTask.class,
        CompileWithJavacTask.class,
        ProcessAarTask.class
})
public class DexClassWithD8Task extends D8Task {
    public final static String ID = "dexClassWithD8";
    public final static String NAME = "编译JVM字节码到DEX";

    public DexClassWithD8Task(ToolchainService tools) {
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
        Task compileJavaTask = project.getTasks().getTask(CompileWithJavacTask.ID);
        String classDirPath = compileJavaTask.getIntermediatePath();
        Set<Path> programPaths = new HashSet<>();
        //Set<String> mainClassNames = new HashSet<>();
        try {
            // 项目的.class
            File classRoot = new File(classDirPath);
            scanClassFiles(classRoot, programPaths);
            // linkResources阶段ASM生成的R.class
            LinkAppResourcesTask linkAppResourcesTask = (LinkAppResourcesTask) project.getTasks().getTask(LinkAppResourcesTask.ID);
            scanClassFiles(new File(linkAppResourcesTask.getRClassDir()), programPaths);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // 依赖库
        Set<Path> classPaths = new ArraySet<>();
        Set<Path> libraryPaths = new ArraySet<>();
        scanDependencyLibs(libraryPaths, classPaths);
        dex(programPaths, libraryPaths, classPaths, null, Paths.get(getIntermediatePath()));
    }

    private void scanMainClassFiles(File classRoot, Set<Path> classFiles, Set<String> classNames) throws IOException {
        Path rootPath = classRoot.toPath();
        String separator = rootPath.getFileSystem().getSeparator();
        Files.walkFileTree(rootPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                String fileName = file.getFileName().toString();
                if (fileName.endsWith(".class")) {
                    classFiles.add(file);

                    Path relativePath = rootPath.relativize(file);
                    String pathStr = relativePath.toString();
                    String className = pathStr
                            .substring(0, pathStr.length() - 6) // 去掉 ".class"
                            .replace(separator, ".");

                    classNames.add(className);
                }
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private void scanDependencyLibs(Set<Path> libraryPaths, Set<Path> classPaths) {
        AndroidCompileWithTiecodecTask task =
                (AndroidCompileWithTiecodecTask) project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID);
        AndroidOutput output = task.getOutput();
        Task processLibraryTask = project.getTasks().getTask(ProcessAarTask.ID);
        for (AndroidLib libFile : output.libs) {
            File file = libFile.file;
            if (file.getName().endsWith("jar")) {
                if (libFile.compileOnly) {
                    classPaths.add(file.toPath());
                } else {
                    libraryPaths.add(file.toPath());
                }
            } else {
                //处理aar
                String cacheName = CacheName.get(file.getPath());
                String aarDirPath = processLibraryTask.getIntermediatePath(cacheName);
                List<File> jarPaths = scanAarJars(new File(aarDirPath));
                for (File jarFile : jarPaths) {
                    if (libFile.compileOnly) {
                        classPaths.add(file.toPath());
                    } else {
                        libraryPaths.add(jarFile.toPath());
                    }
                }
            }
        }
    }

    private List<File> scanAarJars(File aarDir) {
        List<File> result = new LinkedList<>();
        for (File file : aarDir.listFiles()) {
            if (file.getName().endsWith(".jar")) {
                result.add(file);
            }
        }
        return result;
    }
}
