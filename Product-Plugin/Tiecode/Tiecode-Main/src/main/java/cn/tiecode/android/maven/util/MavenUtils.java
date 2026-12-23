package cn.tiecode.android.maven.util;

import com.rapid.api.Platform;

import java.io.File;
import java.util.List;

import cn.tiecode.android.maven.MavenResolver;
import cn.tiecode.compiler.TCPluginRegistry;

public class MavenUtils {

    public static final String MAVEN = "Maven";

    public static final String REMOTE_MAVEN_URL = "https://repo1.maven.org/maven2";
    public static final String REMOTE_GOOGLE_URL = "https://maven.google.com";
    public static final String REMOTE_JITPACK_URL = "https://jitpack.io";

    public static void init() {
        TCPluginRegistry.addAndroidLibResolver(MavenResolver::new);

        File maven = new File(Platform.getSystemPath().getPublicRootPath(), MAVEN);
        if (!maven.exists()) {
            //noinspection ResultOfMethodCallIgnored
            maven.mkdirs();
        }
    }

    public static List<String> getDefaultRemoteUrls() {
        return List.of(REMOTE_MAVEN_URL, REMOTE_GOOGLE_URL, REMOTE_JITPACK_URL);
    }

}
