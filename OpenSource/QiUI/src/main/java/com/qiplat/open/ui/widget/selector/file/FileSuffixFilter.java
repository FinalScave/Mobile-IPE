package com.qiplat.open.ui.widget.selector.file;

import java.util.HashSet;

/**
 * 文件后缀名过滤器
 * @author Scvae
 */
public class FileSuffixFilter implements FileFilter {
    private final HashSet<String> suffixes = new HashSet<>();

    public void addSuffix(String suffix) {
        if (suffix.charAt(0) == '.') {
            suffix = suffix.substring(1);
        }
        this.suffixes.add(suffix);
    }

    public void addSuffixes(String[] suffixes) {
        for (String suffix : suffixes) {
            addSuffix(suffix);
        }
    }

    @Override
    public boolean filter(FileItem item) {
        if (suffixes.isEmpty() || item.isDirectory()) {
            return false;
        }
        String suffix = FileItem.getFileExtension(item.getName());
        return !suffixes.contains(suffix);
    }
}
