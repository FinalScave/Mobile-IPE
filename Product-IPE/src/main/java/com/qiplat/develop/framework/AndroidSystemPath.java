package com.qiplat.develop.framework;

import android.os.Environment;

import com.rapid.api.ext.file.FileSuffixes;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.framework.data.SystemPath;

import java.io.File;

public final class AndroidSystemPath implements SystemPath {
    private final String productName;
    private final String packageName;

    public AndroidSystemPath(String productName, String packageName) {
        this.productName = productName;
        this.packageName = packageName;
    }

    @Override
    public String getPrivateRootPath() {
        return Environment.getExternalStorageDirectory().getAbsolutePath()
                + File.separator + "Android" + File.separator + "data"
                + File.separator + packageName
                + File.separator + "files";
    }

    @Override
    public String getPublicRootPath() {
        return Environment.getExternalStorageDirectory().getAbsolutePath()
                + File.separator + productName;
    }

    @Override
    public String getConfigFilePath() {
        return getPrivateRootPath() + File.separator + "settings" + FileSuffixes.CONFIG_FILE;
    }

    @Override
    public String getCachePath() {
        return getPublicPath(PublicPath.CACHE);
    }

    @Override
    public String getDownloadsPath() {
        return getPublicPath(PublicPath.DOWNLOADS);
    }

    @Override
    public String getLoggingPath() {
        return getPrivatePath(PrivatePath.LOGS);
    }

    @Override
    public String getBackupPath() {
        return getPublicPath(PublicPath.BACKUPS);
    }

    @Override
    public String getPrivatePath(String name) {
        return getPrivateRootPath() + File.separator + name;
    }

    @Override
    public String getPublicPath(String name) {
        return getPublicRootPath() + File.separator + name;
    }
}
