package com.rapid.api.project.file;

import java.io.File;

@FunctionalInterface
public interface FileFilter {
    boolean accept(File file);
}
