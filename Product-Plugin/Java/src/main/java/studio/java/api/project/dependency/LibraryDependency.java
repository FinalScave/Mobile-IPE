package studio.java.api.project.dependency;

import studio.java.api.project.file.FileCollection;

public interface LibraryDependency extends ResolvableDependency {

    FileCollection getFileCollection();
}
