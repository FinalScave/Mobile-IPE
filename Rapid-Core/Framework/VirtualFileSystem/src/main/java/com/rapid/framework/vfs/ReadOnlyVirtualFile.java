package com.rapid.framework.vfs;

import java.io.IOException;
import java.io.OutputStream;

public abstract class ReadOnlyVirtualFile extends AbstractVirtualFile {
    @Override
    public boolean isFile() {
        return false;
    }

    @Override
    public boolean isDirectory() {
        return false;
    }

    @Override
    public boolean isReadOnly() {
        return true;
    }

    @Override
    public VirtualFile getParent() {
        return null;
    }

    @Override
    public VirtualFile[] listChildren() {
        return null;
    }

    @Override
    public VirtualFile findChild(String name) {
        return null;
    }

    @Override
    public void delete() throws IOException {
        throw new IOException("Cannot delete read-only VirtualFile");
    }

    @Override
    public void rename(String newName) throws IOException {
        throw new IOException("Cannot rename read-only VirtualFile");
    }

    @Override
    public OutputStream openOutputStream() throws IOException {
        throw new IOException("Cannot open OutputStream for a read-only VirtualFile");
    }

    @Override
    public VirtualFileSystem getFileSystem() {
        return null;
    }
}
