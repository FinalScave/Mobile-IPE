package studio.java.base.project.dependency;

import androidx.annotation.NonNull;
import androidx.collection.ArraySet;

import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.graph.Dependency;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;

import studio.java.api.project.dependency.DependencyScope;
import studio.java.api.project.dependency.LibraryFile;
import studio.java.api.project.dependency.MavenDependency;

public class MavenDependencyImpl extends AbstractDependency implements MavenDependency {
    private Dependency dependency;
    private final Set<LibraryFile> libraryFiles = new ArraySet<>();
    private final ArrayList<Artifact> relatedArtifacts = new ArrayList<>();

    public MavenDependencyImpl(Dependency dependency) {
        this(dependency, DependencyScope.fromCamelCaseName(dependency.getScope()));
    }

    public MavenDependencyImpl(Dependency dependency, DependencyScope scope) {
        this.dependency = dependency;
        setScope(scope);
    }

    public MavenDependencyImpl(Dependency dependency, String scope) {
        this.dependency = dependency;
        setScope(scope);
    }

    @Override
    public void setScope(DependencyScope scope) {
        super.setScope(scope);
        dependency = dependency.setScope(scope.getScope());
    }

    @Override
    public void setScope(String scope) {
        super.setScope(scope);
        dependency = dependency.setScope(scope);
    }

    @Override
    public Set<LibraryFile> getLibraryFiles() {
        return libraryFiles;
    }

    @NonNull
    @Override
    public String toString() {
        return dependency.getArtifact().toString();
    }

    @Override
    public void resolve() throws Exception {
        libraryFiles.clear();
        for (Artifact artifact : getRelatedArtifacts()) {
            File file = artifact.getFile();
            LibraryFile libraryFile = new BaseLibraryFile(file);
            libraryFile.resolve();
            libraryFiles.add(libraryFile);
        }
    }

    @Override
    public Dependency getDependency() {
        return dependency;
    }

    @Override
    public Collection<Artifact> getRelatedArtifacts() {
        return relatedArtifacts;
    }

    /**
     * 添加相关的artifact
     *
     * @param artifacts 待添加的artifact,必须经过resolve，否则无法正常调用Artifact.getPhysicalFile()
     */
    @Override
    public void addRelatedArtifacts(Collection<Artifact> artifacts) {
        relatedArtifacts.addAll(artifacts);
    }
}
