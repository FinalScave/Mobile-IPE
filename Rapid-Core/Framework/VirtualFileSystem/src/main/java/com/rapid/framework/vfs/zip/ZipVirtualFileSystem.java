package com.rapid.framework.vfs.zip;

import com.rapid.framework.vfs.StandardProtocols;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFileSystem;
import com.rapid.util.file.PathUtils;
import com.rapid.util.text.StringUtils;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ZipVirtualFileSystem extends VirtualFileSystem {
    private static class Holder {
        final static ZipVirtualFileSystem INSTANCE = new ZipVirtualFileSystem();
    }

    protected ZipVirtualFileSystem() { }

    public static ZipVirtualFileSystem getInstance() {
        return Holder.INSTANCE;
    }

    protected Map<String, Map<String, ZipVirtualFile>> archiveFileCache = new HashMap<>();

    @Override
    public String getProtocol() {
        return StandardProtocols.ZIP;
    }

    @Override
    public VirtualFile makeVirtualFile(String path) {
        return makeVirtualFile(URI.create(path));
    }

    @Override
    public VirtualFile makeVirtualFile(URI uri) {
        return makeForEntry(uri.getPath(), uri.getFragment());
    }

    @Override
    public void deleteFile(VirtualFile file) throws IOException {
        throw new IOException("Cannot delete ZipEntry");
    }

    @Override
    public VirtualFile createFile(VirtualFile parent, String name) throws IOException {
        throw new IOException("Cannot createFile for ZipEntry");
    }

    @Override
    public VirtualFile createDirectory(VirtualFile parent, String name) throws IOException {
        throw new IOException("Cannot createDirectory for ZipEntry");
    }

    @Override
    public void moveFile(VirtualFile file, VirtualFile parent) throws IOException {
        throw new IOException("Cannot moveFile for ZipEntry");
    }

    @Override
    public void renameFile(VirtualFile file, String newName) throws IOException {
        throw new IOException("Cannot renameFile for ZipEntry");
    }

    @Override
    public String[] listSubFileName(VirtualFile file) {
        ZipVirtualFile zipEntryVirtualFile = (ZipVirtualFile) file;
        VirtualFile[] children = zipEntryVirtualFile.listChildren();
        if (children == null) {
            return null;
        }
        String[] names = new String[children.length];
        for (int i = 0; i < children.length; i++) {
            names[i] = children[i].getName();
        }
        return names;
    }

    public ZipVirtualFile makeForEntry(String zipPath, String entryName) {
        try {
            resolveArchive(zipPath);
            return archiveFileCache.get(zipPath).get(entryName);
        } catch (IOException e) {
            return null;
        }
    }

    public List<ZipVirtualFile> listRoots(String zipPath) throws IOException {
        resolveArchive(zipPath);

        Map<String, ZipVirtualFile> map = archiveFileCache.get(zipPath);
        List<ZipVirtualFile> roots = new ArrayList<>();
        for (ZipVirtualFile virtualFile : map.values()) {
            if (virtualFile.getEntryName().indexOf('/') == -1) {
                roots.add(virtualFile);
            }
        }
        return roots;
    }

    protected void resolveArchive(String archivePath) throws IOException {
        Map<String, ZipVirtualFile> map = archiveFileCache.get(archivePath);
        if (map == null) {
            map = new HashMap<>();
            archiveFileCache.put(archivePath, map);
            ZipFile zipFile = new ZipFile(archivePath);
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String entryName = entry.getName();

                ZipVirtualFile virtualFile;
                if (entry.isDirectory()) {
                    if (entryName.lastIndexOf('/') != -1) {
                        entryName = entryName.substring(0, entryName.length() - 1);
                    }
                    virtualFile = new ZipVirtualFile(archivePath, zipFile, entryName);
                } else {
                    virtualFile = new ZipVirtualFile(archivePath, zipFile, entry);
                }

                map.put(entryName, virtualFile);

                String[] paths = PathUtils.getHierarchicalPaths(entryName);
                for (String path : paths) {
                    if (!map.containsKey(path)) {
                        ZipVirtualFile dir = new ZipVirtualFile(archivePath, zipFile, path);
                        map.put(path, dir);
                    }
                }
            }
        }
    }

    protected ZipVirtualFile findParent(ZipVirtualFile virtualFile) {
        String parentPath = PathUtils.getParentPath(virtualFile.getPath());
        if (parentPath == null) {
            return null;
        }
        return archiveFileCache.get(virtualFile.zipPath).get(parentPath);
    }

    protected ZipVirtualFile[] listChildren(ZipVirtualFile virtualFile) {
        String path = virtualFile.getPath();
        List<ZipVirtualFile> result = new ArrayList<>();
        Map<String, ZipVirtualFile> map = archiveFileCache.get(virtualFile.zipPath);
        for (Map.Entry<String, ZipVirtualFile> entry : map.entrySet()) {
            if (StringUtils.isEqualIgnoreCase(path, PathUtils.getParentPath(entry.getKey()))) {
                result.add(entry.getValue());
            }
        }
        return result.toArray(new ZipVirtualFile[0]);
    }
}
