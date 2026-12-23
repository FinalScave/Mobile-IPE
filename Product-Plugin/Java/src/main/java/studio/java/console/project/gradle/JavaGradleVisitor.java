package studio.java.console.project.gradle;

import studio.java.base.project.gradle.GradleVisitor;
import studio.java.console.project.JavaConsoleProject;

public class JavaGradleVisitor extends GradleVisitor {
    protected JavaConsoleProject project;

    public JavaGradleVisitor(JavaConsoleProject project) {
        this.project = project;
    }
}
