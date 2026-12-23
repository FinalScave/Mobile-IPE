package com.rapid.api.project.file;

import java.io.File;

/**
 * 文件后缀名过滤器
 */
public class FileExtensionsFilter implements FileFilter {
    private final String[] extensions;

    public FileExtensionsFilter(String[] extensions) {
        this.extensions = extensions;
    }

    @Override
    public boolean accept(File file) {
        for (String suffix : extensions) {
            if (file.getName().endsWith(suffix)) {
                return true;
            }
        }
        return false;
    }
}
