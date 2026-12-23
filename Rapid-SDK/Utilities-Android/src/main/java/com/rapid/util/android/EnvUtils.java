package com.rapid.util.android;

import android.content.Context;

import java.io.File;

public class EnvUtils {
    /**
     * 获取本应用编译环境配置文件夹
     *
     * @param environmentName 编译环境名称
     * @return 返回环境配置文件夹
     */
    public static File getEnvironmentDir(Context context, String environmentName) {
        File environmentDir = new File(context.getFilesDir(), "env");
        environmentDir = new File(environmentDir, environmentName);
        if (!environmentDir.exists()) {
            environmentDir.mkdirs();
        }
        return environmentDir;
    }

    /**
     * 获取插件动态链接库路径
     * @param pkgName 插件包名
     * @return 返回插件动态链接库存放文件夹s
     */
    public static File getPluginLibDir(Context context, String pkgName) {
        File libDir = new File(context.getFilesDir(), "plugin");
        libDir = new File(libDir, pkgName + File.separator + "lib");
        return libDir;
    }
}
