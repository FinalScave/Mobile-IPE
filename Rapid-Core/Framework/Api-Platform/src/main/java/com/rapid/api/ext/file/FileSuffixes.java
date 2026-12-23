package com.rapid.api.ext.file;

import com.rapid.api.project.ProjectManager;

/**
 * 文件后缀名常量类
 * @author Scave
 */
public interface FileSuffixes {
    /**
     * 源码包后缀名
     */
    String SOURCE_ZIP = ProjectManager.SOURCE_ZIP_SUFFIX;

    /**
     * 微程序组件安装包后缀名
     */
    String PROGRAM_PACKAGE = ".rmx";

    /**
     * 编辑器主题包后缀名
     */
    String EDITOR_THEME_PACKAGE = ".reh";

    /**
     * 编辑器主题文件
     */
    String EDITOR_THEME_FILE = ".ref";

    /**
     * 配置文件
     */
    String CONFIG_FILE = ".rcf";

    /**
     * 图片后缀名
     */
    String[] PICTURES = {".jpg", ".png", ".jpeg"};

    /**
     * 字体后缀名
     */
    String[] FONTS = {".ttf", "otf"};

    /**
     * 签名证书后缀名
     */
    String[] CERTS = {".jks", ".keystore"};
}
