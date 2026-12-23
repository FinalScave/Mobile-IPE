package cn.tiecode.android.project.task.dex;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.d8.D8CompileParams;
import com.rapid.api.project.toolchain.android.d8.D8Compiler;
import com.rapid.api.project.toolchain.android.sdk.AndroidSdk;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import cn.tiecode.android.project.task.TiecodeAppTask;

/**
 * D8编译器生成DEX任务
 */
public abstract class D8Task extends TiecodeAppTask {

    public D8Task(ToolchainService tools) {
        super(tools);
    }

    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
    }

    public void dex(Collection<Path> programFiles, Collection<Path> libraryPaths, Collection<Path> classPaths, Path outputDir) throws RuntimeException {
        dex(programFiles, libraryPaths, classPaths, null, outputDir);
    }

    public void dex(Collection<Path> programFiles, Collection<Path> libraryPaths,
                    Collection<Path> classPaths, Collection<String> mainDexClasses, Path outputDir) throws RuntimeException {
        File outputDirFile = new File(outputDir.toUri());
        if (!outputDirFile.exists()) {
            outputDirFile.mkdirs();
        }
        D8Compiler d8 = getTool(Tool.D8);
        D8CompileParams params = new D8CompileParams();
        params.outputDir = outputDir;
        params.outputKind = D8CompileParams.OutputKind.DexIndexed;
        params.debug = variant.isDebug();
        if (variant.isDebug()) {
            params.intermediate = true;
        }
        params.minApiLevel = project.configModel.minSdk;
        if (classPaths != null) {
            params.classpathFiles = classPaths;
        }
        List<Path> allLibraryFiles = new ArrayList<>(getLibraryFiles());
        if (libraryPaths != null) {
            allLibraryFiles.addAll(libraryPaths);
        }
        params.libraryFiles = allLibraryFiles;
        params.programFiles = programFiles;
        if (mainDexClasses != null) {
            params.mainDexClasses = mainDexClasses;
        }
        boolean ok = d8.compile(params, (logLevel, line) -> {
            if (logLevel == Tool.LogLevel.ERROR) {
                logger.error(line);
            }
        });
        if (!ok) {
            throw new RuntimeException("Compilation failed");
        }
    }

    private List<Path> getLibraryFiles() {
        List<Path> path = new ArrayList<>();
        AndroidSdk androidSdk = getTool(Tool.ANDROID_SDK);
        path.add(Paths.get(androidSdk.getAndroidJarPath()));
        path.add(Paths.get(androidSdk.getLambdaCorePath()));
        return path;
    }

    protected List<File> scanJarFilesInDir(File aarDir) {
        List<File> result = new LinkedList<>();
        for (File file : aarDir.listFiles()) {
            if (file.getName().endsWith(".jar")) {
                result.add(file);
            }
        }
        return result;
    }

    protected List<Path> scanDexPaths(File dexRoot) throws IOException {
        List<Path> result = new ArrayList<>();
        Path rootPath = dexRoot.toPath();
        Files.walkFileTree(rootPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                String fileName = file.getFileName().toString();
                if (fileName.endsWith(".dex")) {
                    result.add(file);
                }
                return FileVisitResult.CONTINUE;
            }
        });
        return result;
    }

    protected void scanClassFiles(File classRoot, Set<Path> classFiles) throws IOException {
        Path rootPath = classRoot.toPath();
        Files.walkFileTree(rootPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                String fileName = file.getFileName().toString();
                if (fileName.endsWith(".class")) {
                    classFiles.add(file);
                }
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
