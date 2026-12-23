package com.rapid.api.lang.engine;

import com.rapid.api.lang.engine.baseModel.TextChange;
import com.rapid.api.project.Project;
import com.rapid.api.project.structure.PSObject;
import com.rapid.util.file.FileTreeWalker;
import com.rapid.framework.vfs.local.LocalVirtualFile;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.util.function.Predicate;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultLanguageContext implements LanguageContext {
    protected Map<VirtualFile, String> fileContentMap = new ConcurrentHashMap<>();

    public void addFiles(List<File> files) {
        for (File file : files) {
            VirtualFile virtualFile = new LocalVirtualFile(file);
            fileContentMap.put(virtualFile, virtualFile.asString());
        }
    }

    public void removeFiles(List<File> files) {
        for (File file : files) {
            VirtualFile virtualFile = new LocalVirtualFile(file);
            fileContentMap.remove(virtualFile);
        }
    }

    public void addFilesFromPSObjects(List<PSObject> files) {
        for (PSObject psObject : files) {
            VirtualFile virtualFile = psObject.getVirtualFile();
            fileContentMap.put(virtualFile, virtualFile.asString());
        }
    }

    public void removeFilesFromPSObjects(List<PSObject> files) {
        for (PSObject psObject : files) {
            VirtualFile virtualFile = psObject.getVirtualFile();
            fileContentMap.remove(virtualFile);
        }
    }

    public void addFilesRecursively(File dir, Predicate<File> predicate) {
        FileTreeWalker.walk(dir, new FileTreeWalker.FileTreeVisitor() {
            @Override
            public int preVisitDirectory(File dir) {
                return FileTreeWalker.FileVisitResult.CONTINUE;
            }

            @Override
            public int visitFile(File file) {
                boolean accept = true;
                if (predicate != null) {
                    accept = predicate.test(file);
                }
                if (accept) {
                    VirtualFile virtualFile = new LocalVirtualFile(file);
                    fileContentMap.put(virtualFile, virtualFile.asString());
                }
                return FileTreeWalker.FileVisitResult.CONTINUE;
            }
        });
    }

    @Override
    public String getDynamicContent(VirtualFile virtualFile) {
        return fileContentMap.get(virtualFile);
    }

    @Override
    public void dipOpenProject(Project project) {

    }

    @Override
    public void didCloseProject(Project project) {

    }

    @Override
    public void didChangeDocumentContent(VirtualFile virtualFile, String newText) {
        fileContentMap.put(virtualFile, newText);
    }

    @Override
    public void didChangeDocumentContent(VirtualFile virtualFile, TextChange textChange) {

    }

    @Override
    public void didSaveDocument(VirtualFile virtualFile) {

    }

    @Override
    public void didCloseDocument(VirtualFile virtualFile) {

    }

    @Override
    public void didCreateWorkspaceFile(VirtualFile virtualFile) {
        fileContentMap.put(virtualFile, virtualFile.asString());
    }

    @Override
    public void didDeleteWorkspaceFile(VirtualFile virtualFile) {
        fileContentMap.remove(virtualFile);
    }

    @Override
    public void didRenameWorkspaceFile(VirtualFile oldVirtualFile, VirtualFile newVirtualFile) {
        String text = fileContentMap.get(oldVirtualFile);
        if (text == null) {
            fileContentMap.put(newVirtualFile, newVirtualFile.asString());
        } else {
            fileContentMap.remove(oldVirtualFile);
            fileContentMap.put(newVirtualFile, text);
        }
    }
}
