package com.rapid.api.framework.common.icon;

import android.graphics.drawable.Drawable;

import com.rapid.framework.LazyComponent;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.api.graphics.icon.Icon;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.Service;
import com.rapid.internal.assembly.common.IconServiceAssembler;

/**
 * 图标服务
 */
@ExtendBy(ExtensionPoints.ICON)
@AssembleBy(IconServiceAssembler.class)
public interface IconService extends Service, LazyComponent {
    String DEFAULT_ICON = "DEFAULT_ICON";
    
    String DIRECTORY = "DIRECTORY";
    
    String FILE_UNKNOWN = "FILE_UNKNOWN";

    
    String PROJECT_TEMPLATE_DEFAULT = "PROJECT_TEMPLATE_DEFAULT";
    
    String PROJECT_TYPE_DEFAULT = "PROJECT_TYPE_DEFAULT";
    
    String PROJECT_TYPE_UNKNOWN = "PROJECT_TYPE_UNKNOWN";

    
    String NODE_ARROW_RIGHT = "NODE_ARROW_RIGHT";
    
    String NODE_ARROW_DOWN = "NODE_ARROW_DOWN";

    
    String CODE_TAB_CLOSE = "CODE_TAB_CLOSE";

    String EDITOR_ACTION_RENAME = "EDITOR_ACTION_RENAME";

    String EDITOR_ACTION_GOTO_DEFINITION = "EDITOR_ACTION_GOTO_DEFINITION";

    String EDITOR_ACTION_GOTO_IMPLEMENTATION = "EDITOR_ACTION_GOTO_IMPLEMENTATION";

    String EDITOR_ACTION_FIND_REFERENCE = "EDITOR_ACTION_FIND_REFERENCE";
    
    String EDITOR_ACTION_SOURCE = "EDITOR_ACTION_SOURCE";

    String EDITOR_ACTION_REFACTOR = "EDITOR_ACTION_REFACTOR";

    String EDITOR_ACTION_INDEX = "EDITOR_ACTION_INDEX";

    
    String FILE_CONTROL_ACTION = "FILE_CONTROL_ACTION";
    
    String FILE_CONTROL_UPWARD = "FILE_CONTROL_UPWARD";

    
    String PLUGIN_MENU_SETTING = "PLUGIN_MENU_SETTING";
    
    String PLUGIN_MENU_UNINSTALL = "PLUGIN_MENU_UNINSTALL";
    
    String PLUGIN_MENU_STOP = "PLUGIN_MENU_STOP";
    
    String PLUGIN_MENU_START = "PLUGIN_MENU_START";

    
    String COMPLETION_ICON_BLUE = "COMPLETION_ICON_BLUE";
    
    String COMPLETION_ICON_LIGHT_BLUE = "COMPLETION_ICON_LIGHT_BLUE";
    
    String COMPLETION_ICON_RED = "COMPLETION_ICON_RED";
    
    String COMPLETION_ICON_PINK = "COMPLETION_ICON_PINK";
    
    String COMPLETION_ICON_GREEN = "COMPLETION_ICON_GREEN";
    
    String COMPLETION_ICON_SYMBOL = "COMPLETION_ICON_SYMBOL";

    String FILE_APK = ".apk";
    String FILE_DOC = ".doc";
    String FILE_PPT = ".ppt";
    String FILE_PDF = ".pdf";
    String FILE_XLS = ".xls";

    String FILE_PNG = ".png";
    String FILE_JPG = ".jpg";
    String FILE_MP3 = ".mp3";
    String FILE_AAC = ".aac";
    String FILE_FLAC = ".flac";
    String FILE_MID = ".mid";
    String FILE_OGG = ".ogg";
    String FILE_MP4 = ".mp4";
    String FILE_ZIP = ".zip";
    String FILE_JAR = ".jar";

    String FILE_JAVA = ".java";
    String FILE_TXT = ".txt";
    String FILE_JSON = ".json";
    String FILE_CSML = ".csml";
    String FILE_XML = ".xml";
    String FILE_HTML = ".html";
    String FILE_PROPERTIES = ".properties";
    String FILE_GITIGNORE = ".gitignore";
    String FILE_MARKDOWN = ".md";

    /**
     * 置入图标
     *
     * @param key  键名
     * @param icon 图标
     */
    void putIcon(String key, Icon icon);

    /**
     * 置入图标
     *
     * @param key  键名
     * @param drawable 图标
     */
    void putIcon(String key, Drawable drawable);

    /**
     * 获取图标
     *
     * @param key 键名
     */
    Icon getIcon(String key);

    /**
     * 置入文件图标
     *
     * @param suffixes 文件后缀名
     * @param icon     图标
     */
    void putFileIcon(Icon icon, String... suffixes);

    /**
     * 置入文件图标
     *
     * @param suffixes 文件后缀名
     * @param drawable     图标
     */
    void putFileIcon(Drawable drawable, String... suffixes);

    /**
     * 获取文件图标
     *
     * @param suffix 键名
     */
    Icon getFileIcon(String suffix);
}
