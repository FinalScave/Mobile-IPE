package studio.java.android.page.structure.data;

import android.graphics.drawable.Drawable;

import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.BasePSObject;
import studio.java.api.project.dependency.Dependency;

public class PSDependency extends BasePSObject {
    private Dependency dependency;

    public PSDependency(Dependency dependency) {
        super(new DependencyVirtualFile(dependency));
        this.dependency = dependency;
    }

    @Override
    public boolean isDirectory() {
        return false;
    }

    @Override
    public String getName() {
        return dependency.toString();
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
