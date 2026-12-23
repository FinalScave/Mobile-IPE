package studio.java.base.util.cache;

import java.io.File;

public abstract class AbstractFileCacheStrategy implements CacheNameStrategy {
    protected File file;

    public AbstractFileCacheStrategy(File file) {
        this.file = file;
    }

    public File getFile() {
        return this.file;
    }

}
