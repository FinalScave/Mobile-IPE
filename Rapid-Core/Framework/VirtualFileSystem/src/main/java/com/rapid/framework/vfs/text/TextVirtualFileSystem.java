package com.rapid.framework.vfs.text;

import com.rapid.framework.vfs.StandardProtocols;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFileSystem;
import com.rapid.util.LazyValue;

import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;

public class TextVirtualFileSystem extends VirtualFileSystem {
    final static LazyValue<TextVirtualFileSystem> INSTANCE = LazyValue.create(TextVirtualFileSystem::new);

    private TextVirtualFileSystem() { }

    public static TextVirtualFileSystem getInstance() {
        return INSTANCE.getValue();
    }

    @Override
    public String getProtocol() {
        return StandardProtocols.TEXT;
    }

    @Override
    public VirtualFile makeVirtualFile(String path) {
        return makeFromUri(URI.create(path));
    }

    @Override
    public VirtualFile makeVirtualFile(URI uri) {
        return makeFromUri(uri);
    }

    @Override
    public void deleteFile(VirtualFile file) {
    }

    @Override
    public VirtualFile createFile(VirtualFile parent, String name) {
        return new TextVirtualFile(name);
    }

    @Override
    public VirtualFile createDirectory(VirtualFile parent, String name) {
        throw new UnsupportedOperationException("Cannot createDirectory fot TextVirtualFile");
    }

    @Override
    public void moveFile(VirtualFile file, VirtualFile parent) {
        throw new UnsupportedOperationException("Cannot moveFile fot TextVirtualFile");
    }

    @Override
    public void renameFile(VirtualFile file, String newName) throws IOException {
        TextVirtualFile virtualFile = (TextVirtualFile) file;
        virtualFile.setName(newName);
    }

    @Override
    public String[] listSubFileName(VirtualFile file) {
        return null;
    }

    private TextVirtualFile makeFromUri(URI uri) {
        String raw = uri.toASCIIString();
        int first = raw.indexOf("://");
        if (first == -1) {
            throw new IllegalArgumentException("Invalid URI: " + raw);
        }
        int end = raw.indexOf('/', first + 3);
        String name = URLDecoder.decode(raw.substring(first + 3, end));
        String content = URLDecoder.decode(raw.substring(end + 1));
        return new TextVirtualFile(name, content);
    }
}
