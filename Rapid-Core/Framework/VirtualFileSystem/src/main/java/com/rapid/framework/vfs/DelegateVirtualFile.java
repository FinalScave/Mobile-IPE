package com.rapid.framework.vfs;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;

public class DelegateVirtualFile extends AbstractVirtualFile {
    protected final VirtualFile delegate;

    public DelegateVirtualFile(VirtualFile delegate) {
        this.delegate = delegate;
    }

    @Override
    public String getName() {
        return delegate.getName();
    }

    @Override
    public boolean isFile() {
        return delegate.isFile();
    }

    @Override
    public boolean isDirectory() {
        return delegate.isDirectory();
    }

    @Override
    public boolean isReadOnly() {
        return delegate.isReadOnly();
    }

    @Override
    public VirtualFile getParent() {
        return delegate.getParent();
    }

    @Override
    public VirtualFile[] listChildren() {
        return delegate.listChildren();
    }

    @Override
    public VirtualFile findChild(String name) {
        return delegate.findChild(name);
    }

    @Override
    public InputStream openInputStream() throws IOException {
        return delegate.openInputStream();
    }

    @Override
    public OutputStream openOutputStream() throws IOException {
        return delegate.openOutputStream();
    }

    @Override
    public void delete() throws IOException {
        delegate.delete();
    }

    @Override
    public void rename(String newName) throws IOException {
        delegate.rename(newName);
    }

    @Override
    public URI asURI() {
        return delegate.asURI();
    }

    @Override
    public VirtualFileSystem getFileSystem() {
        return delegate.getFileSystem();
    }
}
