package studio.java.api.maven;

import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.collection.DependencyGraphTransformationContext;
import org.eclipse.aether.collection.DependencyGraphTransformer;
import org.eclipse.aether.graph.DependencyNode;

/**
 * 选择摆烂的ConflictResolver,遇到困难睡大觉，把困难丢给后面的人解决。
 */
public class LazyConflictResolver implements DependencyGraphTransformer {
    @Override
    public DependencyNode transformGraph(DependencyNode node, DependencyGraphTransformationContext context) throws RepositoryException {
        return node;
    }
}
