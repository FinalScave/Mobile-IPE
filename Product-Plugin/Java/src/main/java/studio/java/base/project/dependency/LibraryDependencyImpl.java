package studio.java.base.project.dependency;

import androidx.annotation.NonNull;
import androidx.collection.ArraySet;

import studio.java.api.project.dependency.DependencyScope;
import studio.java.api.project.dependency.LibraryDependency;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.file.FileCollection;

import java.io.File;
import java.util.Set;

public class LibraryDependencyImpl extends AbstractDependency implements LibraryDependency {
    private FileCollection collection;
    private Set<LibraryFile> libraryFiles = new ArraySet<>();

    public LibraryDependencyImpl(FileCollection collection) {
        this.collection = collection;
    }

    public LibraryDependencyImpl(FileCollection collection, DependencyScope scope) {
        this.collection = collection;
        setScope(scope);
    }

    @Override
    public Set<LibraryFile> getLibraryFiles() {
        return libraryFiles;
    }

    @Override
    public void resolve() throws Exception {
        Set<File> files = collection.getFiles();
        for (File file : files) {
            LibraryFile libraryFile = new BaseLibraryFile(file);
            libraryFile.resolve();
            libraryFiles.add(libraryFile);
        }
    }

    @Override
    public FileCollection getFileCollection() {
        return collection;
    }

    @NonNull
    @Override
    public String toString() {
        return "libraries: " + collection.getFiles();
    }
}
