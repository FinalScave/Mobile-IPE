-keep class studio.java.** { public *; }

-keep class groovyjarjarantlr.** { *; }
-keep class org.codehaus.groovy.antlr.** { *; }

-keep class org.eclipse.aether.artifact.DefaultArtifact { private final *; }

-keep class org.apache.maven.repository.internal.DefaultModelCache{
public static org.apache.maven.model.building.ModelCache newInstance(org.eclipse.aether.RepositorySystemSession);
}
-keep class org.apache.maven.repository.internal.DefaultModelResolver{
public <init>(*);
}
-keep class org.apache.maven.repository.internal.RelocatedArtifact{
public <init>(*);
}