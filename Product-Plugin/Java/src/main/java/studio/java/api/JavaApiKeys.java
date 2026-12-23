package studio.java.api;

import com.rapid.framework.data.Key;

import studio.java.api.maven.event.MavenEvent;
import studio.java.api.maven.provider.MavenService;

/**
 * 键名定义
 */
public interface JavaApiKeys {

    /**
     * Maven事件
     */
    Key<MavenEvent> EVENT_MAVEN = new Key<>(MavenEvent.class);
    /**
     * Maven Service
     */
    Key<MavenService> PROVIDER_MAVEN = new Key<>(MavenService.class);
}
