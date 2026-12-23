package com.qiplat.develop;

public interface AppConfig {
    int TIECODE = 1;
    int STUDIO = 2;
    int SYSTEM = TIECODE;

    static boolean isTiecode() {
        return SYSTEM == TIECODE;
    }

    static boolean isStudio() {
        return SYSTEM == STUDIO;
    }

    interface Info {
        String ICP_CODE = "";
    }

    interface Cloud {
        long APP_ID = 5L;
    }

    interface Web {
        String URL_OFFICIAL = "https://wwww.qiplat.com";
        String URL_HELP = "http://tiecode.qiplat.com";
    }

    interface Feature {
        /**
         * 源码包文件后缀名
         */
        String SUFFIX_SOURCE_ZIP = ".tsp";
        /**
         * 是否开启注册App主题的支持
         */
        boolean ENABLED_THEME_APP_REGISTRATION = false;
        /**
         * 是否开启注册编辑器主题的支持
         */
        boolean ENABLED_THEME_EDITOR_REGISTRATION = true;
        /**
         * 默认暗色主题
         */
        boolean DEFAULT_THEME_APP_DARK = true;
    }
}