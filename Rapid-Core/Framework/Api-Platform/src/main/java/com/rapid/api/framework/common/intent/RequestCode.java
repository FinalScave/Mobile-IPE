package com.rapid.api.framework.common.intent;

/**
 * Intent请求码常量
 * @author Scave
 */
public interface RequestCode {

    /**
     * 请求选择文件
     */
    int SELECT_FILE = 10;

    /**
     * 请求选择工程文件
     */
    int SELECT_PROJECT_IMPORT = 11;

    /**
     * 请求选择插件文件
     */
    int SELECT_PLUGIN_INSTALL = 12;

    /**
     * 请求选择工程模板
     */
    int SELECT_PROJECT_TEMPLATE = 13;

    /**
     * 请求选择图片 注：请求码14会冲突
     */
    int SELECT_PICTURE = 15;

    /**
     * 请求创建工程
     */
    int CREATE_PROJECT = 20;

    /**
     * 进入工程
     */
    int ENTER_PROJECT = 30;

    /**
     * 请求访问QQ下载目录
     */
    int PERMIT_ACCESS_QQ = 1001;
}
