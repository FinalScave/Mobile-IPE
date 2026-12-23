package com.rapid.framework.vfs;

import java.io.IOException;
import java.net.URI;

public abstract class VirtualFileSystem {
    private final static String PROTOCOL_SEPARATOR = ":";

    /**
     * 获取虚拟文件系统的协议(如file、jar、http等)
     * @return 协议名称
     */
    public abstract String getProtocol();

    /**
     * 根据路径生成虚拟文件
     * @param path 文件路径
     */
    public abstract VirtualFile makeVirtualFile(String path);

    /**
     * 生成Session
     * @param uri URI对象
     */
    public abstract VirtualFile makeVirtualFile(URI uri);

    /**
     * 删除虚拟文件
     * @param file 欲删除的虚拟文件
     */
    public abstract void deleteFile(VirtualFile file) throws IOException;

    /**
     * 创建虚拟文件
     * @param parent 所处目录
     * @param name 文件名称
     */
    public abstract VirtualFile createFile(VirtualFile parent, String name) throws IOException;

    /**
     * 创建虚拟文件夹
     * @param parent 所处目录
     * @param name 文件名称
     */
    public abstract VirtualFile createDirectory(VirtualFile parent, String name) throws IOException;

    /**
     * 移动虚拟文件
     * @param file 欲移动的文件
     * @param parent 所处目录
     */
    public abstract void moveFile(VirtualFile file, VirtualFile parent) throws IOException;

    /**
     * 重命名虚拟文件
     * @param file 欲删除的虚拟文件
     * @param newName 新名称
     */
    public abstract void renameFile(VirtualFile file, String newName) throws IOException;

    /**
     * 列出所有子文件的名称
     * @param file 虚拟文件
     */
    public abstract String[] listSubFileName(VirtualFile file);

    /**
     * 是否严格区分大小写
     */
    public boolean isCaseSensitive() {
        return true;
    }

    /**
     * 判断文件名是否是正确的
     * @param filename 文件名
     */
    public boolean isValidName(String filename) {
        return !filename.isEmpty() && filename.indexOf('\\') < 0 && filename.indexOf('/') < 0;
    }

    public static String getProtocolOfUrl(String url) {
        int i = url.indexOf(PROTOCOL_SEPARATOR);
        if (i == -1) {
            return null;
        }
        return url.substring(0, i);
    }

    public static String getPathOfUrl(String url) {
        URI uri = URI.create(url);
        return uri.getPath();
    }
}
