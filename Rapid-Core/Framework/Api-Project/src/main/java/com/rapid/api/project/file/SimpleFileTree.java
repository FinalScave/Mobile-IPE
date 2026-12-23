package com.rapid.api.project.file;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SimpleFileTree extends SimpleFileCollection implements FileTree {

    public static SimpleFileTree from(String dirPath) {
        return from(new File(dirPath));
    }

    public static SimpleFileTree from(File dir) {
        SimpleFileTree tree = new SimpleFileTree();
        scanFile(dir, tree);
        return tree;
    }

    @Override
    public FileTree filter(FileFilter filter) {
        SimpleFileTree tree = new SimpleFileTree();
        for (File file : this) {
            if (filter.accept(file)) {
                tree.add(file);
            }
        }
        return tree;
    }

    @Override
    public void accept(FileVisitor visitor) {
        for (File file : this) {
            visitor.visitFile(file);
        }
    }

    @Override
    public FileTree match(PatternFilterable filterable) {
        SimpleFileTree tree = new SimpleFileTree();
        Set<String> includes = filterable.getIncludes();
        if (includes != null) {
            for (File file : this) {
                if (matchAny(file.getPath(), includes)) {
                    tree.add(file);
                }
            }
        }
        Set<String> excludes = filterable.getExcludes();
        if (excludes != null) {
            for (File file : this) {
                if (!matchAny(file.getPath(), excludes)) {
                    tree.add(file);
                }
            }
        }
        return tree;
    }

    private static void scanFile(File file, Set<File> files) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    scanFile(child, files);
                }
            }
        } else if (file.isFile()) {
            files.add(file);
        }
    }

    private boolean matchAny(String path, Set<String> patterns) {
        for (String pattern : patterns) {
            if (path.matches(pattern)) {
                return true;
            }
        }
        return false;
    }
}
