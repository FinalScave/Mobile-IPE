package studio.java.api.maven.provider;

import com.rapid.framework.service.Service;

import studio.java.api.maven.MavenResolver;

/**
 * Maven功能提供器
 */
public interface MavenService extends Service {
    /**
     * 获取MavenResolver
     */
    MavenResolver getMavenResolver();
}
