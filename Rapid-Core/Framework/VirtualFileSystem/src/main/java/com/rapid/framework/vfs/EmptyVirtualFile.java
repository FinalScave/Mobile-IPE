package com.rapid.framework.vfs;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;

public class EmptyVirtualFile extends AbstractVirtualFile {
    private String name;
    private URI uri;

    public EmptyVirtualFile(String name, URI uri) {
        this.name = name;
        this.uri = uri;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getExtension() {
        return null;
    }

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
    public InputStream openInputStream() throws IOException {
        throw new IOException("Cannot open InputStream for EmptyVirtualFile");
    }

    @Override
    public OutputStream openOutputStream() throws IOException {
        throw new IOException("Cannot open OutputStream for EmptyVirtualFile");
    }

    @Override
    public void delete() throws IOException {
        throw new IOException("Cannot delete EmptyVirtualFile");
    }

    @Override
    public void rename(String newName) throws IOException {
        throw new IOException("Cannot rename EmptyVirtualFile");
    }

    @Override
    public URI asURI() {
        return uri;
    }

    @Override
    public VirtualFileSystem getFileSystem() {
        return null;
    }
}
