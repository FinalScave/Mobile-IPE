package studio.java.base.framework.maven;

import com.rapid.api.ext.framework.BaseObject;

import org.eclipse.aether.RepositorySystem;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.collection.CollectRequest;
import org.eclipse.aether.collection.DependencyCollectionException;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.graph.DependencyNode;
import org.eclipse.aether.internal.impl.EnhancedLocalRepositoryManagerFactory;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.repository.LocalRepositoryManager;
import org.eclipse.aether.repository.NoLocalRepositoryManagerException;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.resolution.ArtifactRequest;
import org.eclipse.aether.resolution.DependencyRequest;
import org.eclipse.aether.resolution.DependencyResolutionException;
import org.eclipse.aether.util.graph.visitor.PreorderNodeListGenerator;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

import studio.java.api.JavaApiKeys;
import studio.java.api.maven.CollectVisitor;
import studio.java.api.maven.MavenFactory;
import studio.java.api.maven.MavenResolver;
import studio.java.api.maven.RepositoryConfig;

public class MavenResolverImpl extends BaseObject implements MavenResolver {
    protected RepositorySystem repositorySystem;
    protected RepositorySystemSession session;
    protected HashMap<String, RemoteRepository> repositories = new HashMap<>();
    protected ArtifactRequest artifactRequest;
    protected CollectRequest collectRequest;

    public MavenResolverImpl(String target) {
        File targetFile = new File(target);
        if (!targetFile.exists()) {
            targetFile.mkdirs();
        }
        repositorySystem = MavenFactory.newRepositorySystem();
        session = MavenFactory.newSession(getSystem(), MavenFactory.newLocalRepository(target));
        artifactRequest = new ArtifactRequest();
        collectRequest = new CollectRequest();
        reset();
    }

    public void addRemoteRepository(RemoteRepository repository) {
        repositories.put(repository.getId(), repository);
        artifactRequest.addRepository(repository);
        collectRequest.addRepository(repository);
    }

    @Override
    public void addRemoteRepository(String name, String url) {
        addRemoteRepository(
                MavenFactory.newRemoteRepository(name, url)
        );
    }

    @Override
    public HashMap<String, RemoteRepository> getRemoteRepositories() {
        return repositories;
    }

    @Override
    public RepositorySystem getSystem() {
        return repositorySystem;
    }

    @Override
    public RepositorySystemSession getSession() {
        return session;
    }

    @Override
    public LocalRepository getLocalRepository() {
        return session.getLocalRepository();
    }

    @Override
    public List<Artifact> collectRelatedArtifact(Dependency dependency) throws DependencyResolutionException, DependencyCollectionException {
        collectRequest.setRoot(dependency);
        DependencyNode node = getSystem().collectDependencies(session, collectRequest).getRoot();
        DependencyRequest dependencyRequest = new DependencyRequest();
        dependencyRequest.setRoot(node);
        getSystem().resolveDependencies(session, dependencyRequest);
        CollectVisitor nlg = new CollectVisitor();
        node.accept(nlg);
        return nlg.getArtifacts(true);
    }

    @Override
    public Collection<Dependency> resolve(Dependency dependency) throws DependencyCollectionException, DependencyResolutionException {
        DependencyNode node = resolve2(dependency);
        PreorderNodeListGenerator nlg = new PreorderNodeListGenerator();
        node.accept(nlg);
        return nlg.getDependencies(true);
    }


    @Override
    public DependencyNode resolve2(Dependency dependency) throws DependencyCollectionException, DependencyResolutionException {
        getFramework().dispatchEvent(JavaApiKeys.EVENT_MAVEN, handler -> {
            handler.beforeResolvingDependency(dependency);
        });
        collectRequest.setRoot(dependency);
        DependencyNode node = getSystem().collectDependencies(session, collectRequest).getRoot();
        DependencyRequest dependencyRequest = new DependencyRequest();
        dependencyRequest.setRoot(node);
        getSystem().resolveDependencies(session, dependencyRequest);
        getFramework().dispatchEvent(JavaApiKeys.EVENT_MAVEN, handler -> {
            handler.afterResolvingDependency(dependency);
        });
        return node;
    }

    @Override
    public LocalRepositoryManager getLocalRepositoryManager() throws NoLocalRepositoryManagerException {
        return new EnhancedLocalRepositoryManagerFactory().newInstance(session, getLocalRepository());
    }

    @Override
    public void reset() {
        repositories.clear();
        repositories.put("central",
                new RemoteRepository.Builder("central", "default", RepositoryConfig.CENTRAL).build());
        repositories.put("google",
                new RemoteRepository.Builder("google", "default", RepositoryConfig.GOOGLE).build());
        repositories.put("jcenter",
                new RemoteRepository.Builder("jcenter", "default", RepositoryConfig.JCENTER).build());
        repositories.put("public",
                new RemoteRepository.Builder("public", "default", RepositoryConfig.PUBLIC).build());
        artifactRequest.setRepositories(new ArrayList<>(repositories.values()));
        collectRequest.setRepositories(new ArrayList<>(repositories.values()));
    }
}
