package com.rapid.framework.vfs.jar;

import com.rapid.framework.vfs.StandardProtocols;
import com.rapid.framework.vfs.zip.ZipVirtualFile;
import com.rapid.framework.vfs.zip.ZipVirtualFileSystem;

import java.net.URI;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.zip.ZipFile;

public class JarVirtualFile extends ZipVirtualFile {

    public JarVirtualFile(String path, JarFile zipFile, JarEntry entry) {
        super(path, zipFile, entry);
    }

    public JarVirtualFile(String zipPath, ZipFile zipFile, String dirName) {
        super(zipPath, zipFile, dirName);
    }

    @Override
    public URI asURI() {
        return URI.create(StandardProtocols.JAR + "://" + zipPath + "#" + entry.getName());
    }

    @Override
    public JarVirtualFileSystem getFileSystem() {
        return JarVirtualFileSystem.getInstance();
    }
}
