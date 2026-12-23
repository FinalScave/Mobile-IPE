package studio.java.base.project.dependency;

import com.rapid.api.Platform;

import java.io.File;
import java.io.IOException;
import java.util.Objects;

import studio.java.api.project.dependency.LibraryFile;
import studio.java.base.util.cache.CacheNameStrategy;
import studio.java.base.util.cache.PathAndTimeCacheStrategy;

public class BaseLibraryFile implements LibraryFile {
    private CacheNameStrategy cacheNameStrategy;
    private File file;
    private File jarFile;
    private File resDir;
    private File manifestFile;
    private File jniLibsDir;

    public BaseLibraryFile(File file) {
        this.file = file;
        this.cacheNameStrategy = new PathAndTimeCacheStrategy(file);
    }

    @Override
    public void resolve() throws IOException {
        if (isAar()) {
            String cachePath = Platform.getSystemPath().getCachePath();
            File extractDir = new File(cachePath, ".aar"
                    + File.separator + cacheNameStrategy.getCacheName());
            if (!extractDir.exists()) {
                LibraryFile.extractAar(file, extractDir);
            }
            this.jarFile = new File(extractDir, "classes.jar");
            this.resDir = new File(extractDir, "res");
            this.manifestFile = new File(extractDir, "AndroidManifest.xml");
            this.jniLibsDir = new File(extractDir, "jniLibs");
        } else {
            this.jarFile = file;
        }
    }

    @Override
    public boolean isAar() {
        return file.getName().endsWith(".aar");
    }

    @Override
    public File getFile() {
        return file;
    }

    @Override
    public File getJarFile() {
        return jarFile;
    }

    @Override
    public File getResDir() {
        return resDir;
    }

    @Override
    public File getManifestFile() {
        return manifestFile;
    }

    @Override
    public File getJniLibsDir() {
        return jniLibsDir;
    }

    @Override
    public void setCacheNameStrategy(CacheNameStrategy cacheNameStrategy) {
        this.cacheNameStrategy = cacheNameStrategy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseLibraryFile that = (BaseLibraryFile) o;
        return file.equals(that.file);
    }

    @Override
    public int hashCode() {
        return Objects.hash(file);
    }
}
