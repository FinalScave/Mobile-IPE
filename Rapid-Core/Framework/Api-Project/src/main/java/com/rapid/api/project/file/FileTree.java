package com.rapid.api.project.file;

/**
 * 文件树接口
 */
public interface FileTree extends FileCollection {
    /**
     * 接受visitor访问
     */
    void accept(FileVisitor visitor);

    /**
     * 过滤文件
     * @param filter 过滤器
     */
    @Override
    FileTree filter(FileFilter filter);

    /**
     * 进行匹配然后返回结果文件树
     */
    FileTree match(PatternFilterable filterable);
}
