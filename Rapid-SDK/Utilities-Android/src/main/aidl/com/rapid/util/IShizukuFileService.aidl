package com.rapid.util;

interface IShizukuFileService {
    boolean createNewFile(String path);

    boolean canRead(String path);
    boolean canWrite(String path);
    boolean delete(String path);
    boolean exists(String path);
    boolean isDirectory(String path);
    boolean isFile(String path);
    long lastModified(String path);
    long length(String path);
    String[] list(String path);
    boolean mkdirs(String path);
    boolean renameTo(String path, String dest);

    ParcelFileDescriptor getParcelFileDescriptor(String path);

    boolean setReadable(String path, boolean readable, boolean ownerOnly);
    boolean setWritable(String path, boolean writable, boolean ownerOnly);
    boolean setExecutable(String path, boolean executable, boolean ownerOnly);

    boolean canExecute(String path);
}