package studio.java.android.page.structure.data;

import android.graphics.drawable.Drawable;

import com.rapid.api.project.structure.PSObjectFilter;
import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.BasePSExpandableObject;
import studio.java.api.project.JavaProject;
import studio.java.api.project.dependency.Dependency;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class PSModule extends BasePSExpandableObject {
    private JavaProject project;
    private List<PSDependency> dependencies = new ArrayList<>();

    public PSModule(JavaProject project) {
        super(new ProjectVirtualFile(project));
        this.project = project;
        Set<Dependency> dependencySet = project.getDependencyHandler().getDependencies();
        for (Dependency dependency : dependencySet) {
            PSDependency psDependency = new PSDependency(dependency);
            dependencies.add(psDependency);
        }
    }

    @Override
    public List<? extends PSObject> listChildren(List<PSObjectFilter> filters) {
        return dependencies;
    }

    @Override
    public boolean isDirectory() {
        return true;
    }

    @Override
    public String getName() {
        return project.getName();
    }

    @Override
    public Drawable getIcon() {
        return null;
    }

    @Override
    public int compareTo(PSObject o) {
        return 0;
    }
}
