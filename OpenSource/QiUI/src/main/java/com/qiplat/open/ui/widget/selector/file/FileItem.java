package com.qiplat.open.ui.widget.selector.file;

import java.io.File;

/**
 * 文件项
 *
 * @author Scave
 */
public class FileItem {
    public File file;

    public FileItem(File file) {
        this.file = file;
    }

    public String getName() {
        return file.getName();
    }

    public String getExtension() {
        return getFileExtension(getPath());
    }

    public boolean isDirectory() {
        return file.isDirectory();
    }

    public boolean isFile() {
        return file.isFile();
    }

    public boolean exists() {
        return file.exists();
    }

    public FileItem getParent() {
        File parentFile = file.getParentFile();
        if (parentFile == null) {
            return null;
        } else {
            return new FileItem(parentFile);
        }
    }

    public String getPath() {
        return file.getPath();
    }

    public static String getFileExtension(String path) {
        int i = path.lastIndexOf('.');
        if (i == -1) {
            return path;
        } else {
            return path.substring(i + 1);
        }
    }
}
