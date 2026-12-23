package studio.java.base.project.file;

import androidx.collection.ArraySet;

import studio.java.api.project.file.FileCollection;

import java.io.File;
import java.util.Set;

public class SimpleFileCollection implements FileCollection {
    private Set<File> files;

    public static SimpleFileCollection of(String... paths) {
        SimpleFileCollection collection = new SimpleFileCollection();
        Set<File> set = new ArraySet<>();
        for (String path : paths) {
            set.add(new File(path));
        }
        collection.files = set;
        return collection;
    }

    @Override
    public Set<File> getFiles() {
        return files;
    }
}
