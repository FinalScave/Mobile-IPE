package studio.java.base.project.gradle;

import studio.java.api.project.JavaProject;


public class ProjectGradleVisitor extends GradleVisitor {
    protected JavaProject project;

    public ProjectGradleVisitor(JavaProject project) {
        this.project = project;
    }
}
