package studio.java.api.maven.event;

import com.rapid.framework.event.Event;

import org.eclipse.aether.graph.Dependency;

/**
 * Maven相关事件
 */
public interface MavenEvent extends Event {
    void beforeResolvingDependency(Dependency dependency);

    void afterResolvingDependency(Dependency dependency);
}
