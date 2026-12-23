package cn.tiecode.android.project.task.resources;

import androidx.collection.ArraySet;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.Diagnostic;
import com.rapid.api.logging.URIDiagnostic;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Collection;
import java.util.Set;

import cn.tiecode.android.project.task.TiecodeAppTask;

public abstract class Aapt2Task extends TiecodeAppTask {
    public Aapt2Task(ToolchainService tools) {
        super(tools);
    }

    protected Set<String> scanResFiles(File resRoot) throws IOException {
        Set<String> result = new ArraySet<>();
        Path rootPath = resRoot.toPath();
        Files.walkFileTree(rootPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                result.add(file.toString());
                return FileVisitResult.CONTINUE;
            }
        });
        return result;
    }

    protected static void scanFlatFiles(File flatDir, Collection<String> result) {
        File[] children = flatDir.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            result.add(child.getPath());
        }
    }

    protected void printAapt2Message(String text) {
        if (text.contains("error:")) {
            try {
                int index = 0;
                String textRef = text;
                String sourcePath = textRef.substring(index, textRef.indexOf(':'));
                index = sourcePath.length() + 1;
                textRef = textRef.substring(index);
                String line = textRef.substring(0, textRef.indexOf(':'));
                int lineNum = Integer.parseInt(line);
                index = line.length() + 1;
                textRef = textRef.substring(index);
                URIDiagnostic diagnostic = new URIDiagnostic();
                diagnostic.setSource(new File(sourcePath).toURI());
                diagnostic.setName("..." + sourcePath.substring(sourcePath.lastIndexOf('/')));
                diagnostic.setLineNumber(lineNum);
                diagnostic.setMessage(textRef);
                diagnostic.setKind(Diagnostic.KIND_ERROR);
                logger.diagnostic(diagnostic);
            } catch (Exception e) {
                e.printStackTrace();
                logger.error(text);
            }
        } else {
            logger.info(text);
        }
    }
}
