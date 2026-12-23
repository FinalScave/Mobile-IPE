package studio.java.base.project.dependency;

import androidx.annotation.NonNull;
import androidx.collection.ArraySet;

import studio.java.api.project.JavaProject;
import studio.java.api.project.dependency.DependencyScope;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.dependency.ProjectDependency;

import java.io.File;
import java.util.Set;

public class ProjectDependencyImpl extends AbstractDependency implements ProjectDependency {
    private JavaProject project;
    private Set<LibraryFile> projectAsLibraryFiles = new ArraySet<>(); // 该 ProjectDependency 对应的编译后产物

    public ProjectDependencyImpl(JavaProject project) {
        this.project = project;
    }

    public ProjectDependencyImpl(JavaProject project, DependencyScope scope) {
        this.project = project;
        setScope(scope);
    }

    @Override
    public Set<LibraryFile> getLibraryFiles() {
        return projectAsLibraryFiles;
    }

    @Override
    public JavaProject getProject() {
        return project;
    }

    @Override
    public void addProjectBundleFile(File file) throws Exception {
        LibraryFile libraryFile = new BaseLibraryFile(file);
        libraryFile.resolve();
        projectAsLibraryFiles.add(libraryFile);
    }

    @NonNull
    @Override
    public String toString() {
        return "project: " + project.getName();
    }
}
