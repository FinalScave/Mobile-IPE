package com.rapid.api.project.file;

import java.io.File;
import java.util.List;
import java.util.Set;

/**
 * 文件集合
 */
public interface FileCollection {
    /**
     * 获取所有文件
     */
    Set<File> getFiles();

    /**
     * 过滤文件
     * @param filter 过滤器
     */
    FileCollection filter(FileFilter filter);

    /**
     * 比较两个文件集合有哪些变动
     * @param other 另一个文件集合
     */
    List<FileDifference> diff(FileCollection other);

    /**
     * 是否没有任何东西改变
     */
    boolean isNothingChangeTo(FileCollection other);
}
