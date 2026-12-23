package com.rapid.api.project.file;

import java.io.File;

public class SimpleFileTreeElement implements FileTreeElement {
    private final File file;
    private final String relativePath;

    public SimpleFileTreeElement(File file, String relativePath) {
        this.file = file;
        this.relativePath = relativePath;
    }

    @Override
    public File getFile() {
        return file;
    }

    @Override
    public String getFileName() {
        return file.getName();
    }

    @Override
    public String getRelativePath() {
        return relativePath;
    }

    @Override
    public boolean isDirectory() {
        return file.isDirectory();
    }
}
