package com.rapid.framework.vfs.local;

import com.rapid.framework.vfs.AbstractVirtualFile;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFileSystem;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.util.Objects;

public class LocalVirtualFile extends AbstractVirtualFile {
    private File physicalFile;

    public LocalVirtualFile(File physicalFile) {
        this.physicalFile = physicalFile;
    }

    public LocalVirtualFile(String path) {
        this(new File(path));
    }

    public LocalVirtualFile(URI fileUri) {
        this(new File(fileUri));
    }

    protected void redirectPhysicalFile(File physicalFile) {
        this.physicalFile = physicalFile;
    }

    public File getPhysicalFile() {
        return physicalFile;
    }

    @Override
    public String getName() {
        return physicalFile.getName();
    }

    @Override
    public InputStream openInputStream() throws IOException {
        return new FileInputStream(physicalFile);
    }

    @Override
    public OutputStream openOutputStream() throws IOException {
        return new FileOutputStream(physicalFile);
    }

    @Override
    public void delete() throws IOException {
        getFileSystem().deleteFile(this);
    }

    @Override
    public void rename(String newName) throws IOException {
        getFileSystem().renameFile(this, newName);
    }

    @Override
    public URI asURI() {
        return physicalFile.toURI();
    }

    @Override
    public VirtualFileSystem getFileSystem() {
        return LocalVirtualFileSystem.getInstance();
    }

    @Override
    public String getPath() {
        return physicalFile.getPath();
    }

    @Override
    public boolean isFile() {
        return physicalFile.isFile();
    }

    @Override
    public boolean isDirectory() {
        return physicalFile.isDirectory();
    }

    @Override
    public boolean isReadOnly() {
        return !physicalFile.canWrite();
    }

    @Override
    public VirtualFile getParent() {
        return new LocalVirtualFile(physicalFile.getParent());
    }

    @Override
    public VirtualFile[] listChildren() {
        File[] files = physicalFile.listFiles();
        if (files == null) {
            return null;
        }
        LocalVirtualFile[] result = new LocalVirtualFile[files.length];
        for (int i = 0; i < files.length; i++) {
            result[i] = new LocalVirtualFile(files[i]);
        }
        return result;
    }

    @Override
    public VirtualFile findChild(String name) {
        return new LocalVirtualFile(new File(physicalFile, name));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LocalVirtualFile that = (LocalVirtualFile) o;
        return Objects.equals(physicalFile, that.physicalFile);
    }

    @Override
    public int hashCode() {
        return Objects.hash(physicalFile);
    }
}
