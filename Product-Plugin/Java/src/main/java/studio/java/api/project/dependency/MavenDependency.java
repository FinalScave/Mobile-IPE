package studio.java.api.project.dependency;

import org.eclipse.aether.artifact.Artifact;

import java.util.Collection;

public interface MavenDependency extends ResolvableDependency {

    org.eclipse.aether.graph.Dependency getDependency();

    Collection<Artifact> getRelatedArtifacts();

    void addRelatedArtifacts(Collection<Artifact> artifacts);
}
