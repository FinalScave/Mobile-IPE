package com.rapid.api.project.file;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 基础文件集合类
 * @author Scave
 */
public class SimpleFileCollection extends HashSet<File> implements FileCollection {

    public static SimpleFileCollection of(File... files) {
        SimpleFileCollection collection = new SimpleFileCollection();
        Collections.addAll(collection, files);
        return collection;
    }

    @SafeVarargs
    public static SimpleFileCollection of(Collection<File>... files) {
        SimpleFileCollection collection = new SimpleFileCollection();
        for (Collection<File> file : files) {
            collection.addAll(file);
        }
        return collection;
    }

    @Override
    public Set<File> getFiles() {
        return this;
    }

    @Override
    public FileCollection filter(FileFilter filter) {
        List<File> files = new ArrayList<>();
        for (File file : this) {
            if (filter.accept(file)) {
                files.add(file);
            }
        }
        return of(files);
    }

    @Override
    public List<FileDifference> diff(FileCollection other) {
        List<FileDifference> differences = new ArrayList<>();
        Map<String, File> otherMap = new HashMap<>();
        for (File file : other.getFiles()) {
            otherMap.put(file.getAbsolutePath(), file);
        }
        for (File file : this) {
            if (!otherMap.containsKey(file.getAbsolutePath())) {
                differences.add(new FileDifference(file, FileDifference.Kind.REMOVED));
            } else if (otherMap.get(file.getAbsolutePath()).lastModified() != file.lastModified()) {
                differences.add(new FileDifference(file, FileDifference.Kind.MODIFIED));
            }
        }
        for (File file : otherMap.values()) {
            if (!this.contains(file)) {
                differences.add(new FileDifference(file, FileDifference.Kind.ADDED));
            }
        }
        return differences;
    }

    @Override
    public boolean isNothingChangeTo(FileCollection other) {
        return diff(other).isEmpty();
    }
}
