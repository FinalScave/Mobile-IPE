package com.rapid.framework.vfs.local;

import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFileSystem;
import com.rapid.framework.vfs.StandardProtocols;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.net.URI;

public class LocalVirtualFileSystem extends VirtualFileSystem {
    private static class Holder {
        final static LocalVirtualFileSystem INSTANCE = new LocalVirtualFileSystem();
    }

    private LocalVirtualFileSystem() { }

    public static LocalVirtualFileSystem getInstance() {
        return Holder.INSTANCE;
    }
    @Override
    public String getProtocol() {
        return StandardProtocols.FILE;
    }

    @Override
    public VirtualFile makeVirtualFile(String path) {
        return new LocalVirtualFile(path);
    }

    @Override
    public VirtualFile makeVirtualFile(URI uri) {
        return new LocalVirtualFile(uri);
    }

    @Override
    public void deleteFile(VirtualFile file) throws IOException {
        LocalVirtualFile localVirtualFile = (LocalVirtualFile) file;
        File localFile = localVirtualFile.getPhysicalFile();
        if(localFile == null){
            throw new IOException("File '" + localVirtualFile.getName() + "' is not a real File");
        }
        FileUtils.delete(localFile);
    }

    @Override
    public VirtualFile createFile(VirtualFile parent, String name) throws IOException {
        LocalVirtualFile localVirtualFile = (LocalVirtualFile) parent;
        File file = new File(localVirtualFile.getPhysicalFile(), name);
        if (file.exists()) {
            throw new IOException("File '" + name + "' is already exists");
        }
        file.createNewFile();
        return new LocalVirtualFile(file);
    }

    @Override
    public VirtualFile createDirectory(VirtualFile parent, String name) throws IOException {
        LocalVirtualFile localVirtualFile = (LocalVirtualFile) parent;
        File file = new File(localVirtualFile.getPhysicalFile(), name);
        if (file.exists()) {
            throw new IOException("File '" + name + "' is already exists");
        }
        file.mkdirs();
        return new LocalVirtualFile(file);
    }

    @Override
    public void moveFile(VirtualFile file, VirtualFile parent) throws IOException {
        LocalVirtualFile localFile1 = (LocalVirtualFile) file;
        LocalVirtualFile localFile2 = (LocalVirtualFile) parent;
        File physicalFile = localFile1.getPhysicalFile();
        FileUtils.copyFile(physicalFile, new File(localFile2.getPhysicalFile(), physicalFile.getName()));
        FileUtils.delete(physicalFile);
    }

    @Override
    public void renameFile(VirtualFile file, String newName) throws IOException {
        LocalVirtualFile virtualFile = (LocalVirtualFile) file;
        File newFile = new File(virtualFile.getPhysicalFile().getParent(), newName);
        if (!virtualFile.getPhysicalFile().renameTo(newFile)) {
            throw new IOException("Rename VirtualFile: " + file + " to " + newName + "failed");
        }
        virtualFile.redirectPhysicalFile(newFile);
    }

    @Override
    public String[] listSubFileName(VirtualFile file) {
        LocalVirtualFile localVirtualFile = (LocalVirtualFile) file;
        return localVirtualFile.getPhysicalFile().list();
    }
}
