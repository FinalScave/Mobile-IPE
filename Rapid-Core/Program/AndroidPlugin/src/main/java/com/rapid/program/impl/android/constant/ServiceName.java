package com.rapid.program.impl.android.constant;

/**
 * 插件相关常量类
 * @author Scave
 */
public interface ServiceName {

    /**
     * 私有目录中保存插件文件的文件夹名
     */
    String PLUGIN_OUT_DIR = "plugins";

    /**
     * 私有目录中保存插件odex的文件夹名
     */
    String PLUGIN_ODEX_DIR = "plugins-opt";

    /**
     * Activity来自插件的标志
     */
    String FLAG_ACTIVITY_FROM_PLUGIN = "flag_act_fp";

    String GET_HOST_CONTEXT = "GetHostContext";

    String GET_HOST_RESOURCE = "GetHostRes";

    String GET_HOST_ASSETS = "GetHostAssets";

    String GET_HOST_CLASS_LOADER = "GetHostClassLoader";

    String GET_PLUGIN_DIR = "GetPluginPath";

    String GET_PLUGIN_PKG_NAME = "GetPluginPkgName";

    String GET_PLUGIN_PKG_INFO = "GetPluginPkgInfo";
}
