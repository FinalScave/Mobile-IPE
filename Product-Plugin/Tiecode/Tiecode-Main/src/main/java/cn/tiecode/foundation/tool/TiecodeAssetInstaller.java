package cn.tiecode.foundation.tool;

import android.content.Context;

import com.rapid.util.crypto.SecurityUtils;
import com.rapid.util.file.FileUtils;
import com.rapid.util.file.StreamUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

class TiecodeAssetInstaller {
    private static final Map<String, String> ASSET_MD5_CACHE = new HashMap<>();
    private final Context context;

    TiecodeAssetInstaller(Context context) {
        this.context = context;
    }

    boolean isFileInstalled(String assetPath, File targetFile) throws IOException {
        return targetFile.exists() && getAssetMD5(assetPath).equals(SecurityUtils.getFileMD5(targetFile));
    }

    void installFile(String assetPath, File targetFile) throws IOException {
        FileUtils.ensureParentDir(targetFile);
        if (targetFile.exists()) {
            targetFile.setWritable(true);
        }
        try (InputStream input = context.getAssets().open(assetPath);
             FileOutputStream output = new FileOutputStream(targetFile)) {
            StreamUtils.copyStream(input, output);
        }
    }

    private String getAssetMD5(String assetPath) throws IOException {
        synchronized (ASSET_MD5_CACHE) {
            String cached = ASSET_MD5_CACHE.get(assetPath);
            if (cached != null) {
                return cached;
            }
        }
        String md5;
        try (InputStream input = context.getAssets().open(assetPath)) {
            md5 = SecurityUtils.getStreamMD5(input);
        }
        synchronized (ASSET_MD5_CACHE) {
            ASSET_MD5_CACHE.put(assetPath, md5);
        }
        return md5;
    }
}
