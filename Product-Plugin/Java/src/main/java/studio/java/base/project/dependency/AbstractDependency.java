package studio.java.base.project.dependency;

import studio.java.api.project.dependency.Dependency;
import studio.java.api.project.dependency.DependencyScope;

public abstract class AbstractDependency implements Dependency {

    private DependencyScope scope = DependencyScope.API;

    public void setScope(DependencyScope scope) {
        this.scope = scope;
    }

    public void setScope(String scope) {
        this.scope = DependencyScope.valueOf(scope);
    }

    @Override
    public DependencyScope getScope() {
        return scope;
    }
}
