package studio.java.api.project.dependency;

import com.rapid.framework.data.Resettable;

import studio.java.api.maven.MavenResolver;

import java.util.Set;

/**
 * 依赖处理器
 */
public interface DependencyHandler extends Resettable {
    /**
     * 获取所有依赖
     */
    Set<Dependency> getDependencies();

    void addDependency(Dependency dependency);

    void addDependencies(Dependency... dependencies);

    void addDependencies(Set<Dependency> dependencies);

    Set<ProjectDependency> getProjectDependencies();

    void accept(DependencyVisitor visitor);

    void accept(DependencyVisitor2 visitor);

    void resolveDependencies(ResolveCallback callback);

    void setMavenResolver(MavenResolver mavenResolver);

    interface ResolveCallback {
        void onResolve(Dependency dependency);
        void onSuccess();
        void onFailure(Dependency dependency, Throwable cause);
    }

}
