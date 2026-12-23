package com.rapid.api.ext.vfs;

import android.net.Uri;

import androidx.documentfile.provider.DocumentFile;

import com.rapid.api.Platform;
import com.rapid.framework.vfs.AbstractVirtualFile;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFileSystem;
import com.rapid.util.file.FileUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.util.Objects;

public class AndroidUriVirtualFile extends AbstractVirtualFile {
    public final static String PROTOCOL = "android_uri";
    protected final Uri uri;

    public AndroidUriVirtualFile(Uri uri) {
        this.uri = uri;
    }

    @Override
    public String getName() {
        return FileUtils.getFileName(uri.getPath());
    }

    @Override
    public boolean isFile() {
        DocumentFile documentFile = DocumentFile.fromSingleUri(Platform.getApplicationContext(), uri);
        if (documentFile == null) {
            return false;
        }
        return documentFile.isFile();
    }

    @Override
    public boolean isDirectory() {
        DocumentFile documentFile = DocumentFile.fromSingleUri(Platform.getApplicationContext(), uri);
        if (documentFile == null) {
            return false;
        }
        return documentFile.isDirectory();
    }

    @Override
    public boolean isReadOnly() {
        DocumentFile documentFile = DocumentFile.fromSingleUri(Platform.getApplicationContext(), uri);
        if (documentFile == null) {
            return true;
        }
        return !documentFile.canWrite();
    }

    @Override
    public VirtualFile getParent() {
        DocumentFile documentFile = DocumentFile.fromTreeUri(Platform.getApplicationContext(), uri);
        if (documentFile == null) {
            return null;
        }
        DocumentFile parentFile = documentFile.getParentFile();
        if (parentFile == null) {
            return null;
        }
        return new AndroidUriVirtualFile(parentFile.getUri());
    }

    @Override
    public VirtualFile[] listChildren() {
        DocumentFile documentFile = DocumentFile.fromTreeUri(Platform.getApplicationContext(), uri);
        if (documentFile == null) {
            return null;
        }
        DocumentFile[] documentFiles = documentFile.listFiles();
        VirtualFile[] children = new AndroidUriVirtualFile[documentFiles.length];
        for (int i = 0; i < documentFiles.length; i++) {
            children[i] = new AndroidUriVirtualFile(documentFiles[i].getUri());
        }
        return children;
    }

    @Override
    public InputStream openInputStream() throws IOException {
        return Platform.getApplicationContext().getContentResolver().openInputStream(uri);
    }

    @Override
    public OutputStream openOutputStream() throws IOException {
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
        return URI.create(uri.toString());
    }

    @Override
    public VirtualFileSystem getFileSystem() {
        return AndroidUriVirtualFileSystem.getInstance();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AndroidUriVirtualFile that = (AndroidUriVirtualFile) o;
        return Objects.equals(uri, that.uri);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uri);
    }
}
