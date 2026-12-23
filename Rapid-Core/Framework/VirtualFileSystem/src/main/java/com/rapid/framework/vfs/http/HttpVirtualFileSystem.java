package com.rapid.framework.vfs.http;

import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFileSystem;
import com.rapid.util.LazyValue;

import java.io.IOException;
import java.net.URI;

public class HttpVirtualFileSystem extends VirtualFileSystem {
    public final static String PROTOCOL = "http";
    private static class Holder {
        final static LazyValue<HttpVirtualFileSystem> INSTANCE = LazyValue.create(HttpVirtualFileSystem::new);
    }
    public static HttpVirtualFileSystem getInstance() {
        return Holder.INSTANCE.getValue();
    }

    private HttpVirtualFileSystem() { }

    @Override
    public String getProtocol() {
        return PROTOCOL;
    }

    @Override
    public VirtualFile makeVirtualFile(String path) {
        return new HttpVirtualFile(path);
    }

    @Override
    public VirtualFile makeVirtualFile(URI uri) {
        return new HttpVirtualFile(uri.toString());
    }

    @Override
    public void deleteFile(VirtualFile file) throws IOException {
        throw new IOException("Cannot delete HttpVirtualFile");
    }

    @Override
    public VirtualFile createFile(VirtualFile parent, String name) throws IOException {
        throw new IOException("Cannot create HttpVirtualFile");
    }

    @Override
    public VirtualFile createDirectory(VirtualFile parent, String name) throws IOException {
        throw new IOException("Cannot create HttpVirtualFile");
    }

    @Override
    public void moveFile(VirtualFile file, VirtualFile parent) throws IOException {
        throw new IOException("Cannot move HttpVirtualFile");
    }

    @Override
    public void renameFile(VirtualFile file, String newName) throws IOException {
        throw new IOException("Cannot rename HttpVirtualFile");
    }

    @Override
    public String[] listSubFileName(VirtualFile file) {
        return null;
    }
}
