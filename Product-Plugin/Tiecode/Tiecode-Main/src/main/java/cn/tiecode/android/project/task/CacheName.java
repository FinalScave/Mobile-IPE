package cn.tiecode.android.project.task;

import com.rapid.util.crypto.SecurityUtils;

public final class CacheName {
    public static String get(String path) {
        return SecurityUtils.getPathMD5(path);
    }
}
