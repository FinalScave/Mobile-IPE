package com.qiplat.open.ui.widget.selector.file;

import java.util.List;

/**
 * 文件扫描器接口
 * @author Scvae
 */
public interface FileScanner {
    /**
     * 扫描一个目录中的所有子文件
     * @param parent 目录
     */
    List<FileItem> scanFiles(FileItem parent, FileFilter filter);
}
