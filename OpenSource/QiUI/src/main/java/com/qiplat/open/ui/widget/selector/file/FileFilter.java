package com.qiplat.open.ui.widget.selector.file;

/**
 * 文件过滤器
 * @author Scave
 */
public interface FileFilter {
    /**
     * 是否过滤掉某文件项目
     * @param item FileItem
     */
    boolean filter(FileItem item);
}
