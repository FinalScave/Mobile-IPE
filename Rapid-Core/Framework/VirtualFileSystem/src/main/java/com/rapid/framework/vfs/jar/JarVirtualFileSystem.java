package com.rapid.framework.vfs.jar;

import com.rapid.framework.vfs.StandardProtocols;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.zip.ZipVirtualFile;
import com.rapid.framework.vfs.zip.ZipVirtualFileSystem;
import com.rapid.util.file.PathUtils;

import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class JarVirtualFileSystem extends ZipVirtualFileSystem {
    private static class Holder {
        final static JarVirtualFileSystem INSTANCE = new JarVirtualFileSystem();
    }

    private JarVirtualFileSystem() {
    }

    public static JarVirtualFileSystem getInstance() {
        return Holder.INSTANCE;
    }
    @Override
    public String getProtocol() {
        return StandardProtocols.JAR;
    }

    @Override
    public void deleteFile(VirtualFile file) throws IOException {
        throw new IOException("Cannot delete JarEntry");
    }

    @Override
    public VirtualFile createFile(VirtualFile parent, String name) throws IOException {
        throw new IOException("Cannot createFile for JarEntry");
    }

    @Override
    public VirtualFile createDirectory(VirtualFile parent, String name) throws IOException {
        throw new IOException("Cannot createDirectory for JarEntry");
    }

    @Override
    public void moveFile(VirtualFile file, VirtualFile parent) throws IOException {
        throw new IOException("Cannot moveFile for JarEntry");
    }

    @Override
    public void renameFile(VirtualFile file, String newName) throws IOException {
        throw new IOException("Cannot renameFile for JarEntry");
    }

    @Override
    protected void resolveArchive(String archivePath) throws IOException {
        Map<String, ZipVirtualFile> map = archiveFileCache.get(archivePath);
        if (map == null) {
            map = new HashMap<>();
            archiveFileCache.put(archivePath, map);
            JarFile jarFile = new JarFile(archivePath);
            Enumeration<? extends JarEntry> entries = jarFile.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String entryName = entry.getName();

                JarVirtualFile virtualFile;
                if (entry.isDirectory()) {
                    if (entryName.lastIndexOf('/') != -1) {
                        entryName = entryName.substring(0, entryName.length() - 1);
                    }
                    virtualFile = new JarVirtualFile(archivePath, jarFile, entryName);
                } else {
                    virtualFile = new JarVirtualFile(archivePath, jarFile, entry);
                }

                map.put(entryName, virtualFile);

                String[] paths = PathUtils.getHierarchicalPaths(entryName);
                for (String path : paths) {
                    if (!map.containsKey(path)) {
                        JarVirtualFile dir = new JarVirtualFile(archivePath, jarFile, path);
                        map.put(path, dir);
                    }
                }
            }
        }
    }
}
