package studio.java.base.project.file;

import androidx.collection.ArraySet;

import studio.java.api.project.file.FileTree;
import studio.java.api.project.file.FileVisitor;
import studio.java.api.project.file.PatternFilterable;

import java.io.File;
import java.util.Set;

public class SimpleFileTree implements FileTree {
    private Set<File> files = new ArraySet<>();

    public static SimpleFileTree from(String path) {
        SimpleFileTree tree = new SimpleFileTree();
        File file = new File(path);
        scanFile(file, tree.files);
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

    @Override
    public void accept(FileVisitor visitor) {
        for (File file : files) {
            visitor.visitFile(file);
        }
    }

    @Override
    public FileTree match(PatternFilterable filterable) {
        Set<File> newSet = new ArraySet<>();
        SimpleFileTree tree = new SimpleFileTree();
        Set<String> includes = filterable.getIncludes();
        if (includes != null) {
            for (File file : files) {
                if (matchAny(file.getPath(), includes)) {
                    newSet.add(file);
                }
            }
        }
        Set<String> excludes = filterable.getExcludes();
        if (excludes != null) {
            for (File file : files) {
                if (!matchAny(file.getPath(), excludes)) {
                    newSet.add(file);
                }
            }
        }
        tree.files = newSet;
        return tree;
    }

    private boolean matchAny(String path, Set<String> patterns) {
        for (String pattern : patterns) {
            if (path.matches(pattern)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Set<File> getFiles() {
        return files;
    }
}
