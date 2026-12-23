package studio.java.android.project.gradle;

import studio.java.android.project.AndroidProject;
import studio.java.base.project.gradle.GradleVisitor;

public class AndroidGradleVisitor extends GradleVisitor {
    protected AndroidProject project;

    public AndroidGradleVisitor(AndroidProject project) {
        this.project = project;
    }
}
