package studio.java.api.project.dependency;


public interface DependencyVisitor {
    void visitMavenDependency(MavenDependency dependency);

    void visitLibraryDependency(LibraryDependency dependency);

    void visitProjectDependency(ProjectDependency dependency);
}
