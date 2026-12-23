package studio.java.api.project.dependency;


public interface DependencyVisitor2 {

    void visitResolvableDependency(ResolvableDependency dependency);

    void visitProjectDependency(ProjectDependency dependency);
}
