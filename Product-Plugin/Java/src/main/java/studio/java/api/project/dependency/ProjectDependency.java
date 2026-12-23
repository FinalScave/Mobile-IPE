package studio.java.api.project.dependency;

import java.io.File;

import studio.java.api.project.JavaProject;

public interface ProjectDependency extends Dependency {
    JavaProject getProject();

    void addProjectBundleFile(File file) throws Exception;
}
