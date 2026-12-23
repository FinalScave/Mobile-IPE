package studio.java.base.project.dependency;

import androidx.collection.ArraySet;

import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.collection.DependencyCollectionException;
import org.eclipse.aether.graph.DependencyNode;
import org.eclipse.aether.resolution.DependencyResolutionException;
import org.eclipse.aether.util.version.GenericVersionScheme;
import org.eclipse.aether.version.Version;

import java.io.File;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Set;

import studio.java.api.maven.MavenResolver;
import studio.java.api.project.dependency.Dependency;
import studio.java.api.project.dependency.DependencyHandler;
import studio.java.api.project.dependency.DependencyScope;
import studio.java.api.project.dependency.DependencyVisitor;
import studio.java.api.project.dependency.DependencyVisitor2;
import studio.java.api.project.dependency.LibraryDependency;
import studio.java.api.project.dependency.MavenDependency;
import studio.java.api.project.dependency.ProjectDependency;
import studio.java.api.project.dependency.ResolvableDependency;

/**
 * 基础依赖处理器
 */
public class BaseDependencyHandler implements DependencyHandler {
    protected Set<Dependency> dependencies = new ArraySet<>();
    /**
     * 用于保存经依赖冲突排查后的MavenDependency且会展开依赖的树形关系
     * key:String 为 依赖的Group-artifactID
     * value:MavenDependency 为 针对依赖创建的MavenDependency
     */
    protected HashMap<String, MavenDependency> resolvedMavenDependencies = new HashMap<>();
    protected HashMap<String, Integer> resolvedMavenDependencyDepths = new HashMap<>();
    private MavenResolver mavenResolver;

    @Override
    public Set<Dependency> getDependencies() {
        return dependencies;
    }

    @Override
    public void addDependency(Dependency dependency) {
        dependencies.add(dependency);
    }

    @Override
    public void addDependencies(Dependency... dependencies) {
        Collections.addAll(this.dependencies, dependencies);
    }

    @Override
    public void addDependencies(Set<Dependency> dependencies) {
        this.dependencies.addAll(dependencies);
    }

    @Override
    public Set<ProjectDependency> getProjectDependencies() {
        Set<ProjectDependency> set = new ArraySet<>();
        accept(new DependencyVisitor() {
            @Override
            public void visitMavenDependency(MavenDependency dependency) {
            }

            @Override
            public void visitProjectDependency(ProjectDependency dependency) {
                set.add(dependency);
            }

            @Override
            public void visitLibraryDependency(LibraryDependency dependency) {
            }
        });
        return set;
    }

    @Override
    public void accept(DependencyVisitor visitor) {
        for (Dependency dependency : dependencies) {
            if (dependency instanceof LibraryDependency) {
                visitor.visitLibraryDependency((LibraryDependency) dependency);
            } else if (dependency instanceof ProjectDependency) {
                ProjectDependency projectDependency = (ProjectDependency) dependency;
                visitor.visitProjectDependency(projectDependency);
            }
        }
        for (MavenDependency dependency : resolvedMavenDependencies.values()) {
            visitor.visitMavenDependency(dependency);
        }
    }

    @Override
    public void accept(DependencyVisitor2 visitor) {
        for (Dependency dependency : dependencies) {
            if (dependency instanceof ProjectDependency) {
                ProjectDependency projectDependency = (ProjectDependency) dependency;
                visitor.visitProjectDependency(projectDependency);
            } else if (dependency instanceof ResolvableDependency) {
                if (!(dependency instanceof MavenDependency)) {
                    visitor.visitResolvableDependency((ResolvableDependency) dependency);
                }
            }
        }
        for (MavenDependency dependency : resolvedMavenDependencies.values()) {
            visitor.visitResolvableDependency(dependency);
        }
    }

    @Override
    public void resolveDependencies(ResolveCallback callback) {
        for (Dependency dependency : dependencies) {
            if (dependency instanceof ResolvableDependency) {
                callback.onResolve(dependency);
                try {
                    if (dependency instanceof MavenDependency) {
                        resolveLatestMavenDependency((MavenDependency) dependency);
//                        resolveNearestMavenDependency((MavenDependency) dependency, 0);
                        continue;
                    }
                    ((ResolvableDependency) dependency).resolve();
                } catch (Exception e) {
                    callback.onFailure(dependency, e);
                }
            }
        }
        callback.onSuccess();
    }

    protected void resolveNearestMavenDependency(MavenDependency mavenDependency, int depth) {
        try {
            org.eclipse.aether.graph.Dependency aetherDependency = mavenDependency.getDependency();
            DependencyNode node = mavenResolver.resolve2(aetherDependency);
            checkAndCollectNearestDependency(node.getDependency(), depth);
            for (DependencyNode child : node.getChildren()) {
                resolveNearestMavenDependency(
                        new MavenDependencyImpl(child.getDependency(),
                                DependencyScope.fromCamelCaseName(child.getDependency().getScope())),
                        depth + 1);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    protected void resolveLatestMavenDependency(MavenDependency mavenDependency) {
        try {
            org.eclipse.aether.graph.Dependency aetherDependency = mavenDependency.getDependency();
            Collection<org.eclipse.aether.graph.Dependency> dependencies = mavenResolver.resolve(aetherDependency);
            for (org.eclipse.aether.graph.Dependency dependency : dependencies) {
                checkAndCollectLatestDependency(dependency);
            }
            mavenDependency.resolve();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //根据maven的依赖冲突解决方案来实现收集
    protected void checkAndCollectNearestDependency(org.eclipse.aether.graph.Dependency dependency, int depth) throws Exception {
        String ga = artifactToGA(dependency.getArtifact());
        MavenDependency newMavenDependency = new MavenDependencyImpl(dependency, DependencyScope.COMPILE);
        switch (DependencyScope.fromCamelCaseName(dependency.getScope())) {
            case COMPILE:
            case API:
            case IMPLEMENTATION:
                //暂时全部以compile适配
                newMavenDependency = new MavenDependencyImpl(dependency, DependencyScope.COMPILE);
        }
        newMavenDependency.addRelatedArtifacts(Collections.singleton(dependency.getArtifact()));
        newMavenDependency.resolve();
        if (resolvedMavenDependencies.containsKey(ga)) {
            //判断newMavenDependency对应版本下的file是否可用
            boolean newFileAvailable = checkDependencyFileAvailableWithRetry(newMavenDependency);
            Integer oldDepth = resolvedMavenDependencyDepths.get(ga);
            if (oldDepth == null) {
                oldDepth = 114514; //为null则默认不可信
            }
            if ((depth < oldDepth) && newFileAvailable) {
                resolvedMavenDependencies.put(ga, newMavenDependency);
                resolvedMavenDependencyDepths.put(ga, depth);
            }
        } else {
            checkDependencyFileAvailableWithRetry(newMavenDependency);
            resolvedMavenDependencies.put(ga, newMavenDependency);
            resolvedMavenDependencyDepths.put(ga, depth);
        }
    }

    protected MavenDependency checkAndCollectLatestDependency(org.eclipse.aether.graph.Dependency dependency) throws Exception {
        String ga = artifactToGA(dependency.getArtifact());
        MavenDependency newMavenDependency = new MavenDependencyImpl(dependency, DependencyScope.COMPILE);
        switch (DependencyScope.fromCamelCaseName(dependency.getScope())) {
            case COMPILE:
            case API:
            case IMPLEMENTATION:
                //暂时全部以compile适配
                newMavenDependency = new MavenDependencyImpl(dependency, DependencyScope.COMPILE);
        }
        newMavenDependency.addRelatedArtifacts(Collections.singleton(dependency.getArtifact()));
        newMavenDependency.resolve();
        if (resolvedMavenDependencies.containsKey(ga)) {
            MavenDependency resolvedDependency = resolvedMavenDependencies.get(ga);
            GenericVersionScheme versionScheme = new GenericVersionScheme();
            Version resolvedVersion = versionScheme.parseVersion(
                    resolvedDependency.getDependency().getArtifact().getVersion());
            Version newVersion = versionScheme.parseVersion(dependency.getArtifact().getVersion());
            //判断newMavenDependency对应版本下的file是否可用
            boolean newFileAvailable = checkDependencyFileAvailableWithRetry(newMavenDependency);
            boolean oldFileAvailable = checkDependencyFileAvailableWithRetry(resolvedDependency);
            /*
              进行依赖替换的情况:
              1.当已存依赖的源文件不可达，而新依赖可达
              2.当新依赖版本更高且源文件可达
             */
            if ((!oldFileAvailable && newFileAvailable)
                    || (newFileAvailable && newVersion.compareTo(resolvedVersion) > 0)) {
                resolvedMavenDependencies.put(ga, newMavenDependency);
                return newMavenDependency;
            }
            return resolvedDependency;
        } else {
            checkDependencyFileAvailableWithRetry(newMavenDependency); //防止出现第一个依赖不完整
            resolvedMavenDependencies.put(ga, newMavenDependency);
            return newMavenDependency;
        }
    }

    private boolean checkDependencyFileAvailableWithRetry(MavenDependency dependency) {
        File dependencyFile = dependency.getDependency().getArtifact().getFile();
        boolean available = dependencyFile != null && dependencyFile.exists();
        if (!available) {
            try {
                mavenResolver.resolve(dependency.getDependency());
            } catch (DependencyCollectionException | DependencyResolutionException e) {
                e.printStackTrace();
                return false;
            }
            File dependencyFile2 = dependency.getDependency().getArtifact().getFile();
            return dependencyFile2 != null && dependencyFile2.exists();
        }
        return true;
    }

    public void setMavenResolver(MavenResolver mavenResolver) {
        this.mavenResolver = mavenResolver;
    }

    @Override
    public void reset() {
        dependencies.clear();
        resolvedMavenDependencies.clear();
        resolvedMavenDependencyDepths.clear();
    }

    public static String artifactToGA(Artifact artifact) {
        return String.format("%s:%s", artifact.getGroupId(),
                artifact.getArtifactId());
    }
}
