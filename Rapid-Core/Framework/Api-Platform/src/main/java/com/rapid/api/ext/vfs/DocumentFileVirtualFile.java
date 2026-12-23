package com.rapid.api.ext.vfs;

import android.net.Uri;

import androidx.documentfile.provider.DocumentFile;

import com.rapid.api.Platform;
import com.rapid.framework.vfs.AbstractVirtualFile;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFileSystem;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.util.Objects;

public class DocumentFileVirtualFile extends AbstractVirtualFile {
    public final static String PROTOCOL = "android_document";
    protected final DocumentFile documentFile;

    public DocumentFileVirtualFile(DocumentFile documentFile) {
        this.documentFile = documentFile;
    }

    @Override
    public String getName() {
        return documentFile.getName();
    }

    @Override
    public boolean isFile() {
        return documentFile.isFile();
    }

    @Override
    public boolean isDirectory() {
        return documentFile.isDirectory();
    }

    @Override
    public boolean isReadOnly() {
        return !documentFile.canWrite();
    }

    @Override
    public VirtualFile getParent() {
        DocumentFile parentFile = documentFile.getParentFile();
        if (parentFile == null) {
            return null;
        }
        return new DocumentFileVirtualFile(parentFile);
    }

    @Override
    public VirtualFile[] listChildren() {
        DocumentFile[] documentFiles = documentFile.listFiles();
        VirtualFile[] children = new DocumentFileVirtualFile[documentFiles.length];
        for (int i = 0; i < documentFiles.length; i++) {
            children[i] = new DocumentFileVirtualFile(documentFiles[i]);
        }
        return children;
    }

    @Override
    public InputStream openInputStream() throws IOException {
        Uri uri = documentFile.getUri();
        return Platform.getApplicationContext().getContentResolver().openInputStream(uri);
    }

    @Override
    public OutputStream openOutputStream() throws IOException {
        Uri uri = documentFile.getUri();
        return Platform.getApplicationContext().getContentResolver().openOutputStream(uri);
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
        return URI.create(documentFile.getUri().toString());
    }

    @Override
    public VirtualFileSystem getFileSystem() {
        return DocumentFileVirtualFileSystem.getInstance();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DocumentFileVirtualFile that = (DocumentFileVirtualFile) o;
        return Objects.equals(documentFile, that.documentFile);
    }

    @Override
    public int hashCode() {
        return Objects.hash(documentFile);
    }
}
