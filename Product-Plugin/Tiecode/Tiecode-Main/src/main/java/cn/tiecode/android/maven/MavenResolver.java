package cn.tiecode.android.maven;

import android.text.TextUtils;

import com.rapid.api.Platform;
import com.rapid.api.logging.Logger;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

import cn.tiecode.android.maven.util.MavenUtils;
import cn.tiecode.compiler.component.TCAndroidLibResolver;
import cn.tiecode.compiler.platform.android.AndroidLib;

public class MavenResolver implements TCAndroidLibResolver  {

    private Downloader downloader;

    @Override
    public Set<AndroidLib> resolve(String path) {
        Set<AndroidLib> results = new HashSet<>();
        Logger logger = Platform.getProject().getLogger();

        if (TextUtils.isEmpty(path)) {
            return results;
        }

        String[] parts = path.split(":");
        if (parts.length < 3) {
            return results;
        }

        String groupId = parts[0];
        String artifactId = parts[1];
        String version = parts[2];

        if (TextUtils.isEmpty(groupId) || TextUtils.isEmpty(artifactId) || TextUtils.isEmpty(version)) {
            logger.error("依赖标识符格式错误，期望 组织名:项目名:版本");
            return results;
        }

        if (downloader == null) {
            downloader = new Downloader();
            downloader.setRemotes(MavenUtils.getDefaultRemoteUrls());
            downloader.setMaven(new File(Platform.getSystemPath().getPublicRootPath(), MavenUtils.MAVEN));
            downloader.setLogListener(new Downloader.LogListener() {
                @Override
                public void info(String message) {
                    Platform.getProject().getLogger().info("依赖 ==> " + message);
                }

                @Override
                public void warn(String message) {
                    Platform.getProject().getLogger().warning("依赖 ==> " + message);
                }

                @Override
                public void debug(String message) {

                }

                @Override
                public void error(String message) {
                    Platform.getProject().getLogger().error("依赖 ==> " + message);
                }
            });
        }

        File file = downloader.download(groupId, artifactId, version);
        if (file == null || !file.exists()) {
            logger.error("依赖 ==> 依赖下载失败 " + path);
            return results;
        } else {
            logger.info("依赖 ==> 已加载依赖：" + file.getName());
        }

        AndroidLib lib = new AndroidLib();
        lib.file = file;
        results.add(lib);

        return results;
    }

}
