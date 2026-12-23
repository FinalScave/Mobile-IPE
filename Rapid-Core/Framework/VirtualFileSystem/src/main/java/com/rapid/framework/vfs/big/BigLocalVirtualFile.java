package com.rapid.framework.vfs.big;

import com.rapid.framework.vfs.AsyncVirtualFile;
import com.rapid.framework.vfs.local.LocalVirtualFile;

import java.io.File;
import java.net.URI;

public class BigLocalVirtualFile extends LocalVirtualFile implements AsyncVirtualFile {
    public BigLocalVirtualFile(File physicalFile) {
        super(physicalFile);
    }

    public BigLocalVirtualFile(String path) {
        super(path);
    }

    public BigLocalVirtualFile(URI fileUri) {
        super(fileUri);
    }
}
