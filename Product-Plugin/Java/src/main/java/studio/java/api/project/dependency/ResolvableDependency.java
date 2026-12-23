package studio.java.api.project.dependency;

public interface ResolvableDependency extends Dependency {
    void resolve() throws Exception;
}
