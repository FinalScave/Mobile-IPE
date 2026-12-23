package com.rapid.util.android;

import android.os.Build;

import java.nio.file.Path;
import java.nio.file.Paths;

public final class PathUtils {
    public static String relative(String currentDir, String path) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Path dir = Paths.get(currentDir);
            Path target = Paths.get(path);
            return dir.relativize(target).toString();
        } else {
            if (path.startsWith(currentDir)) {
                return path.substring(currentDir.length() + 1);
            } else {
                return path;
            }
        }
    }
}
