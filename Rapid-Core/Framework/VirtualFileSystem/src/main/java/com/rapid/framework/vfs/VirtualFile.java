package com.rapid.framework.vfs;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;

/**
 * 不同组件之间数据连接的桥梁
 */
public interface VirtualFile {
    /**
     * 获取当前VirtualFile的名称
     */
    String getName();

    /**
     * 获取虚拟文件扩展名
     */
    String getExtension();

    /**
     * 获取虚拟文件路径
     * @return 路径
     */
    String getPath();

    /**
     * 是否为文件
     */
    boolean isFile();

    /**
     * 是否为文件夹
     */
    boolean isDirectory();

    /**
     * 是否为只读文件
     * @return 返回是否为只读文件
     */
    boolean isReadOnly();

    /**
     * 获取父目录虚拟文件
     */
    VirtualFile getParent();

    /**
     * 列出所有子文件
     */
    VirtualFile[] listChildren();

    /**
     * 获取指定名称的子文件
     * @param name 子文件名
     */
    VirtualFile findChild(String name);

    /**
     * 打开输入流准备读取
     * @return 输入流对象
     */
    InputStream openInputStream() throws IOException;

    /**
     * 打开输出流准备写出
     * @return 输出流对象
     */
    OutputStream openOutputStream() throws IOException;

    /**
     * 删除文件
     */
    void delete() throws IOException;

    /**
     * 重命名文件
     */
    void rename(String newName) throws IOException;

    /**
     * 将当前数据包转换为字节数组
     * @return 字节数组
     */
    byte[] asBytes();

    /**
     * 将当前数据包转换为字符串内容
     * @return String
     */
    String asString();

    /**
     * 将当前数据包转换为URI
     * @return URI
     */
    URI asURI();

    /**
     * 取当前文件的虚拟文件系统
     */
    VirtualFileSystem getFileSystem();

    @Override
    int hashCode();

    @Override
    boolean equals(Object obj);
}
