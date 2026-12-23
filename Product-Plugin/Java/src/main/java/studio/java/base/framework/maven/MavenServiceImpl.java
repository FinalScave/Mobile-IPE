package studio.java.base.framework.maven;

import com.rapid.api.ext.framework.BaseService;

import studio.java.api.PublicPathExt;
import studio.java.api.maven.MavenResolver;
import studio.java.api.maven.provider.MavenService;

public class MavenServiceImpl extends BaseService implements MavenService {
    private MavenResolver resolver;

    @Override
    public MavenResolver getMavenResolver() {
        if (resolver == null) {
            String mavenDirPath = getSystemPath().getPublicPath(PublicPathExt.MAVEN);
            resolver = new MavenResolverImpl(mavenDirPath);
        }
        return resolver;
    }
}
