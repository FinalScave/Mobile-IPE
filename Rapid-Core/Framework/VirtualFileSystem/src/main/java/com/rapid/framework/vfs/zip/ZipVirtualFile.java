package com.rapid.framework.vfs.zip;

import com.rapid.framework.vfs.AbstractVirtualFile;
import com.rapid.framework.vfs.StandardProtocols;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.util.file.FileUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.util.Objects;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ZipVirtualFile extends AbstractVirtualFile {
    protected String zipPath;
    protected ZipFile zipFile;
    protected ZipEntry entry;
    protected String dirName;

    public ZipVirtualFile(String zipPath, ZipFile zipFile, ZipEntry entry) {
        this.zipPath = zipPath;
        this.zipFile = zipFile;
        this.entry = entry;
    }

    public ZipVirtualFile(String zipPath, ZipFile zipFile, String dirName) {
        this.zipPath = zipPath;
        this.zipFile = zipFile;
        this.dirName = dirName;
    }

    protected String getEntryName() {
        return entry != null ? entry.getName() : dirName;
    }

    @Override
    public String getName() {
        return FileUtils.getFileName(getEntryName());
    }

    @Override
    public String getPath() {
        return getEntryName();
    }

    @Override
    public boolean isFile() {
        return entry != null;
    }

    @Override
    public boolean isDirectory() {
        return entry == null;
    }

    @Override
    public boolean isReadOnly() {
        return true;
    }

    @Override
    public VirtualFile getParent() {
        return getFileSystem().findParent(this);
    }

    @Override
    public VirtualFile[] listChildren() {
        return getFileSystem().listChildren(this);
    }

    @Override
    public InputStream openInputStream() throws IOException {
        if (entry == null) {
            throw new IOException("Cannot open OutputStream for ZipEntry Directory");
        }
        return zipFile.getInputStream(entry);
    }

    @Override
    public OutputStream openOutputStream() throws IOException {
        throw new IOException("Cannot open OutputStream for ZipEntry");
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
        return URI.create(StandardProtocols.ZIP + "://" + zipPath + "#" + entry.getName());
    }

    @Override
    public ZipVirtualFileSystem getFileSystem() {
        return ZipVirtualFileSystem.getInstance();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ZipVirtualFile that = (ZipVirtualFile) o;
        return Objects.equals(zipPath, that.zipPath) && Objects.equals(zipFile, that.zipFile) && Objects.equals(entry, that.entry) && Objects.equals(dirName, that.dirName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(zipPath, zipFile, entry, dirName);
    }
}
