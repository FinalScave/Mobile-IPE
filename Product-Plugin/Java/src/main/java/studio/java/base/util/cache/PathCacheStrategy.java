package studio.java.base.util.cache;

import com.rapid.util.crypto.SecurityUtils;

import java.io.File;

public class PathCacheStrategy extends AbstractFileCacheStrategy {
    public PathCacheStrategy(File file) {
        super(file);
    }

    @Override
    public String getCacheName() {
        return SecurityUtils.getPathMD5(file.getPath());
    }
}
