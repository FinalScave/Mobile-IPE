package com.rapid.api.ext.vfs;

import android.net.Uri;

import androidx.documentfile.provider.DocumentFile;

import com.rapid.api.Platform;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFileSystem;

import java.io.IOException;
import java.net.URI;

public class DocumentFileVirtualFileSystem extends VirtualFileSystem {
    private static class Holder {
        final static DocumentFileVirtualFileSystem INSTANCE = new DocumentFileVirtualFileSystem();
    }

    private DocumentFileVirtualFileSystem() { }

    public static DocumentFileVirtualFileSystem getInstance() {
        return Holder.INSTANCE;
    }
    @Override
    public String getProtocol() {
        return DocumentFileVirtualFile.PROTOCOL;
    }

    @Override
    public VirtualFile makeVirtualFile(String path) {
        DocumentFile documentFile = DocumentFile.fromSingleUri(Platform.getApplicationContext(), Uri.parse(path));
        return new DocumentFileVirtualFile(documentFile);
    }

    @Override
    public VirtualFile makeVirtualFile(URI uri) {
        DocumentFile documentFile = DocumentFile.fromSingleUri(
                Platform.getApplicationContext(),
                Uri.parse(uri.toString())
        );
        return new DocumentFileVirtualFile(documentFile);
    }

    @Override
    public void deleteFile(VirtualFile file) throws IOException {

    }

    @Override
    public VirtualFile createFile(VirtualFile parent, String name) throws IOException {
        return null;
    }

    @Override
    public VirtualFile createDirectory(VirtualFile parent, String name) throws IOException {
        return null;
    }

    @Override
    public void moveFile(VirtualFile file, VirtualFile parent) throws IOException {

    }

    @Override
    public void renameFile(VirtualFile file, String newName) throws IOException {

    }

    @Override
    public String[] listSubFileName(VirtualFile file) {
        return new String[0];
    }
}
