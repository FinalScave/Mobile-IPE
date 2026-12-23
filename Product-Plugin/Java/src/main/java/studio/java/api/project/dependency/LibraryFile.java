package studio.java.api.project.dependency;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import studio.java.base.util.cache.CacheNameStrategy;

/**
 * 依赖文件模型
 */
public interface LibraryFile {
    void resolve() throws IOException;

    boolean isAar();

    File getFile();

    File getJarFile();

    File getResDir();

    File getManifestFile();

    File getJniLibsDir();

    void setCacheNameStrategy(CacheNameStrategy cacheNameStrategy);

    public static File extractAar(File aarFile, File extractDir) throws IOException {
        ZipFile zipFile = new ZipFile(aarFile);
        Enumeration<?> entries = zipFile.entries();
        byte[] bytes = new byte[1024];
        if (extractDir.mkdirs()) {
            while (entries.hasMoreElements()) {
                ZipEntry zipEntry = (ZipEntry) entries.nextElement();
                File file = new File(extractDir, zipEntry.getName());
                if (zipEntry.isDirectory()) {
                    file.mkdirs();
                } else {
                    if (file.getParentFile() != null && !file.getParentFile().exists())
                        file.getParentFile().mkdirs();
                    if (!file.exists())
                        file.createNewFile();
                    InputStream is = zipFile.getInputStream(zipEntry);
                    FileOutputStream fos = new FileOutputStream(file);
                    while (true) {
                        int read = is.read(bytes);
                        if (read == -1) {
                            break;
                        }
                        fos.write(bytes, 0, read);
                    }
                    is.close();
                    fos.close();
                }
            }
            zipFile.close();
        }
        return new File(extractDir, "classes.jar");
    }

    public static File extractAar(String aarPath, String extractPath) throws IOException {
        return extractAar(new File(aarPath), new File(extractPath));
    }
}
