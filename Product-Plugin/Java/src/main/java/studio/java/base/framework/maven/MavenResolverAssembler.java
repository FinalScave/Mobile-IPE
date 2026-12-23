package studio.java.base.framework.maven;

import com.rapid.framework.Rapid;
import com.rapid.framework.extension.assembly.Assembler;
import studio.java.api.JavaApiKeys;
import studio.java.api.maven.MavenResolver;

public class MavenResolverAssembler implements Assembler<MavenResolver> {
    @Override
    public MavenResolver assemble(int unitId, String identifier) {
        return Rapid.getInstance().getService(JavaApiKeys.PROVIDER_MAVEN).getMavenResolver();
    }
}
