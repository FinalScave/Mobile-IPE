package com.rapid.api.project.file;

import java.io.File;

/**
 * 文件后缀名过滤器
 */
public class FileExtensionFilter implements FileFilter {
    private final String extension;

    public FileExtensionFilter(String extension) {
        this.extension = extension;
    }

    @Override
    public boolean accept(File file) {
        if (file.getName().endsWith(extension)) {
            return true;
        }
        return false;
    }
}
