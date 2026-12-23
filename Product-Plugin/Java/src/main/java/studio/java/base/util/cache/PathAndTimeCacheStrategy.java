package studio.java.base.util.cache;

import com.rapid.util.crypto.SecurityUtils;

import java.io.File;

public class PathAndTimeCacheStrategy extends AbstractFileCacheStrategy {
    public PathAndTimeCacheStrategy(File file) {
        super(file);
    }

    @Override
    public String getCacheName() {
        return SecurityUtils.getPathAndTimeMD5(file);
    }
}
