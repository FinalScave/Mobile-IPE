package com.rapid.api.ext.vfs;

import android.net.Uri;

import androidx.documentfile.provider.DocumentFile;

import com.rapid.api.Platform;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFileSystem;

import java.io.IOException;
import java.net.URI;

public class AndroidUriVirtualFileSystem extends VirtualFileSystem {
    private static class Holder {
        final static AndroidUriVirtualFileSystem INSTANCE = new AndroidUriVirtualFileSystem();
    }

    private AndroidUriVirtualFileSystem() { }

    public static AndroidUriVirtualFileSystem getInstance() {
        return Holder.INSTANCE;
    }

    @Override
    public String getProtocol() {
        return AndroidUriVirtualFile.PROTOCOL;
    }

    @Override
    public VirtualFile makeVirtualFile(String path) {
        return new AndroidUriVirtualFile(Uri.parse(path));
    }

    @Override
    public VirtualFile makeVirtualFile(URI uri) {
        return new AndroidUriVirtualFile(Uri.parse(uri.toString()));
    }

    @Override
    public void deleteFile(VirtualFile file) throws IOException {
        AndroidUriVirtualFile virtualFile = (AndroidUriVirtualFile) file;
        DocumentFile documentFile = DocumentFile.fromSingleUri(Platform.getApplicationContext(), virtualFile.uri);
        if (documentFile != null) {
            documentFile.delete();
        }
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
        AndroidUriVirtualFile virtualFile = (AndroidUriVirtualFile) file;
        DocumentFile documentFile = DocumentFile.fromTreeUri(Platform.getApplicationContext(), virtualFile.uri);
        if (documentFile != null) {
            documentFile.renameTo(newName);
        }
    }

    @Override
    public String[] listSubFileName(VirtualFile file) {
        return new String[0];
    }
}
