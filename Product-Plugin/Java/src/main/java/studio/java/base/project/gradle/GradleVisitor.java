package studio.java.base.project.gradle;

import studio.java.api.project.JavaProject;

import org.codehaus.groovy.antlr.treewalker.VisitorAdapter;


public class GradleVisitor extends VisitorAdapter {

    protected static String getRealPath(JavaProject project, String path) {
        if (path.charAt(0) == ':') {
            path = path.substring(1);
            return project.getRootProject().path(path);
        } else if (path.startsWith("../")) {
            return getRelativePath(project, path);
        } else {
            return project.path(path);
        }
    }

    private static String getRelativePath(JavaProject project, String path) {
        while (path.startsWith("../")) {
            path = path.substring(3);
            project = project.getParent();
        }
        if (project == null) {
            return path;
        }
        return project.path(path);
    }
}
