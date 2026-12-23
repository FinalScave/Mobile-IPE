package com.rapid.util.file;

import java.io.File;

public final class PathUtils {
    public static String[] splitPath(String path) {
        if (path.indexOf('/') == -1) {
            return new String[]{path};
        } else {
            return path.split("/");
        }
    }

    /**
     * 获取层级路径，比如a/b/c，则会返回{a, a/b, a/b/c}
     *
     * @param fullPath 完整路径
     */
    public static String[] getHierarchicalPaths(String fullPath) {
        if (fullPath.indexOf('/') == -1) {
            return new String[]{fullPath};
        }
        String[] strings = fullPath.split("/");
        String[] result = new String[strings.length];
        StringBuilder currPath = new StringBuilder();
        for (int i = 0; i < strings.length; i++) {
            if (i > 0) {
                currPath.append('/');
            }
            currPath.append(strings[i]);
            result[i] = currPath.toString();
        }
        return result;
    }

    public static String getParentPath(String path) {
        int i = path.lastIndexOf('/');
        if (i == -1) {
            return null;
        }
        return path.substring(0, i);
    }
}
