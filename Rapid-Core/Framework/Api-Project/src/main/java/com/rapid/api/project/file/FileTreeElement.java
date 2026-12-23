package com.rapid.api.project.file;

import java.io.File;

public interface FileTreeElement {
    File getFile();

    String getFileName();

    String getRelativePath();

    boolean isDirectory();
}
