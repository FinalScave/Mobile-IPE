package studio.java.api.maven;

import com.rapid.framework.data.Resettable;
import com.rapid.framework.extension.annotation.AssembleBy;

import org.eclipse.aether.RepositorySystem;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.collection.DependencyCollectionException;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.graph.DependencyNode;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.repository.NoLocalRepositoryManagerException;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.resolution.DependencyResolutionException;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;

import studio.java.base.framework.maven.MavenResolverAssembler;

@AssembleBy(MavenResolverAssembler.class)
public interface MavenResolver extends Resettable {

    void addRemoteRepository(String name, String url);

    HashMap<String, RemoteRepository> getRemoteRepositories();

    RepositorySystem getSystem();

    RepositorySystemSession getSession();

    LocalRepository getLocalRepository();

    List<Artifact> collectRelatedArtifact(Dependency dependency) throws DependencyResolutionException, DependencyCollectionException;

    DependencyNode resolve2(Dependency dependency) throws DependencyCollectionException, DependencyResolutionException;

    Collection<Dependency> resolve(Dependency dependency) throws DependencyCollectionException, DependencyResolutionException;

    LocalRepositoryManager getLocalRepositoryManager() throws NoLocalRepositoryManagerException;
}
