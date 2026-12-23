package com.rapid.api.framework.common.setting;

/**
 * App设置项键名定义
 */
public interface AppSettingKeys {
    /**
     * 是否使用单机版UI
     */
    String USE_STANDALONE_UI = "USE_STANDALONE_UI";
    /**
     * 是否首次启动、
     */
    String APP_FIRST_START = "APP_FIRST_START";
    /**
     * 是否已尝试授权QQ目录
     */
    String REQUEST_QQ_DIR_PERMISSION = "REQUEST_QQ_DIR_PERMISSION";
    /**
     * 是否已阅读用户协议
     */
    String USER_SCHEME_READ = "USER_SCHEME_READ";
    /**
     * UserBean的数据
     * 不可用作读取的用户数据，需另获取用户信息
     */
    String USER_BEAN_DATA = "USER_BEAN_DATA";
    /**
     * 编辑器亮主题
     */
    String THEME_EDITOR_LIGHT = "THEME_EDITOR_LIGHT";
    /**
     * 编辑器暗主题
     */
    String THEME_EDITOR_DARK = "THEME_EDITOR_DARK";
    /**
     * APP主题ID
     */
    String THEME_APP_ID = "THEME_APP_ID";
    /**
     * 已收藏的文件夹
     */
    String FILE_MARKED_DIRS = "FILE_MARKED_DIRS";

    /**
     * 项目展示分列数
     */
    String PROJECT_DISPLAY_COLUMN_COUNT = "PROJECT_DISPLAY_COLUMN_COUNT";
}
