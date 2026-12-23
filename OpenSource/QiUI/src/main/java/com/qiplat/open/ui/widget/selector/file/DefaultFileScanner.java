package com.qiplat.open.ui.widget.selector.file;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 默认文件扫描器
 *
 * @author Scave
 */
public class DefaultFileScanner implements FileScanner {
    @Override
    public List<FileItem> scanFiles(FileItem parent, FileFilter filter) {
        File[] files = parent.file.listFiles();
        if (files == null) {
            return null;
        }
        List<FileItem> items = new ArrayList<>(files.length);
        for (File file : files) {
            FileItem item = new FileItem(file);
            if (filter.filter(item)) {
                continue;
            }
            items.add(item);
        }
        return items;
    }
}
