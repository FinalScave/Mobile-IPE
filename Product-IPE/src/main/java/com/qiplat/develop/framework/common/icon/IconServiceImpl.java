package com.qiplat.develop.framework.common.icon;

import android.graphics.drawable.Drawable;
import android.util.ArrayMap;

import androidx.annotation.DrawableRes;

import com.rapid.api.framework.common.icon.IconService;
import com.rapid.api.graphics.icon.DrawableIcon;
import com.rapid.api.graphics.icon.Icon;
import com.rapid.api.graphics.icon.ResIcon;
import com.qiplat.develop.R;
import com.rapid.framework.annotation.Desc;
import com.rapid.api.ext.framework.LazyService;

import java.util.Map;

public class IconServiceImpl extends LazyService implements IconService {
    private final Map<@Desc("File Extension or Icon Type") String, Icon> iconMap = new ArrayMap<>();

    private void putIcon(String key, @DrawableRes int resId) {
        putIcon(key, new ResIcon(resId));
    }

    private void putFileIcon(String suffix, @DrawableRes int resId) {
        if (suffix.charAt(0) == '.') {
            suffix = suffix.substring(1);
        }
        putIcon(suffix, new ResIcon(resId));
    }

    @Override
    public void doInitialize() {
        putIcon(IconService.DEFAULT_ICON, R.mipmap.ic_launcher);
        putIcon(IconService.DIRECTORY, R.drawable.ic_directory);
        putIcon(IconService.FILE_UNKNOWN, R.drawable.ic_file_unknown);

        putIcon(IconService.PROJECT_TEMPLATE_DEFAULT, R.drawable.ic_project_template_defalut);
        putIcon(IconService.PROJECT_TYPE_DEFAULT, R.drawable.ic_project_type_default);
        putIcon(IconService.PROJECT_TYPE_UNKNOWN, R.drawable.ic_project_type_unknown);

        putIcon(IconService.NODE_ARROW_DOWN, R.drawable.ic_arrow_down);
        putIcon(IconService.NODE_ARROW_RIGHT, R.drawable.ic_arrow_right);

        putIcon(IconService.CODE_TAB_CLOSE, R.drawable.ic_tab_close);
        putIcon(IconService.EDITOR_ACTION_RENAME, R.drawable.ic_editor_action_rename);
        putIcon(IconService.EDITOR_ACTION_GOTO_DEFINITION, R.drawable.ic_editor_action_gotodef);
        putIcon(IconService.EDITOR_ACTION_GOTO_IMPLEMENTATION, R.drawable.ic_editor_action_gotoimpl);
        putIcon(IconService.EDITOR_ACTION_SOURCE, R.drawable.ic_editor_action_source);
        putIcon(IconService.EDITOR_ACTION_REFACTOR, R.drawable.ic_editor_action_code);
        putIcon(IconService.EDITOR_ACTION_FIND_REFERENCE, R.drawable.ic_editor_action_reference);
        putIcon(IconService.EDITOR_ACTION_INDEX, R.drawable.ic_editor_action_symbol);

        putIcon(IconService.FILE_CONTROL_ACTION, R.drawable.ic_file_selector_menu);
        putIcon(IconService.FILE_CONTROL_UPWARD, R.drawable.ic_file_selector_upward);

        putIcon(IconService.PLUGIN_MENU_SETTING, R.drawable.ic_menu_plugin_setting);
        putIcon(IconService.PLUGIN_MENU_UNINSTALL, R.drawable.ic_menu_plugin_uninstall);
        putIcon(IconService.PLUGIN_MENU_START, R.drawable.ic_menu_plugin_start);
        putIcon(IconService.PLUGIN_MENU_STOP, R.drawable.ic_menu_plugin_stop);

        putIcon(IconService.COMPLETION_ICON_SYMBOL, R.drawable.ic_class_symbol);
        putIcon(IconService.COMPLETION_ICON_BLUE, R.drawable.ic_box_blue);
        putIcon(IconService.COMPLETION_ICON_LIGHT_BLUE, R.drawable.ic_box_light_blue);
        putIcon(IconService.COMPLETION_ICON_PINK, R.drawable.ic_box_pink);
        putIcon(IconService.COMPLETION_ICON_RED, R.drawable.ic_box_red);
        putIcon(IconService.COMPLETION_ICON_GREEN, R.drawable.ic_box_green);

        putFileIcon(IconService.FILE_APK, R.drawable.ic_file_apk);
        putFileIcon(IconService.FILE_DOC, R.drawable.ic_file_word);
        putFileIcon(IconService.FILE_PPT, R.drawable.ic_file_ppt);
        putFileIcon(IconService.FILE_PDF, R.drawable.ic_file_pdf);
        putFileIcon(IconService.FILE_XLS, R.drawable.ic_file_excel);
        putFileIcon(IconService.FILE_PNG, R.drawable.ic_file_png);
        putFileIcon(IconService.FILE_JPG, R.drawable.ic_file_png);
        putFileIcon(IconService.FILE_MP3, R.drawable.ic_file_mp3);
        putFileIcon(IconService.FILE_AAC, R.drawable.ic_file_mp3);
        putFileIcon(IconService.FILE_FLAC, R.drawable.ic_file_mp3);
        putFileIcon(IconService.FILE_MID, R.drawable.ic_file_mp3);
        putFileIcon(IconService.FILE_OGG, R.drawable.ic_file_mp3);
        putFileIcon(IconService.FILE_MP4, R.drawable.ic_file_mp4);

        putFileIcon(IconService.FILE_ZIP, R.drawable.ic_file_zip);
        putFileIcon(IconService.FILE_JAR, R.drawable.ic_file_jar);

        putFileIcon(IconService.FILE_JAVA, R.drawable.ic_file_java);
        putFileIcon(IconService.FILE_TXT, R.drawable.ic_file_text);
        putFileIcon(IconService.FILE_JSON, R.drawable.ic_file_json);
        putFileIcon(IconService.FILE_CSML, R.drawable.ic_file_csml);
        putFileIcon(IconService.FILE_XML, R.drawable.ic_file_xml);
        putFileIcon(IconService.FILE_HTML, R.drawable.ic_file_html);
        putFileIcon(IconService.FILE_PROPERTIES, R.drawable.ic_file_properties);
        putFileIcon(IconService.FILE_GITIGNORE, R.drawable.ic_file_gitignore);
        putFileIcon(IconService.FILE_MARKDOWN, R.drawable.ic_file_markdown);
    }

    @Override
    public void putIcon(String key, Icon icon) {
        iconMap.put(key, icon);
    }

    @Override
    public void putIcon(String key, Drawable drawable) {
        putIcon(key, new DrawableIcon(drawable));
    }

    @Override
    public Icon getIcon(String key) {
        Icon icon = iconMap.get(key);
        return icon;
    }

    @Override
    public void putFileIcon(Icon icon, String... suffixes) {
        for (String suffix : suffixes) {
            if (suffix.charAt(0) == '.') {
                suffix = suffix.substring(1);
            }
            iconMap.put(suffix, icon);
        }
    }

    @Override
    public void putFileIcon(Drawable drawable, String... suffixes) {
        putFileIcon(new DrawableIcon(drawable), suffixes);
    }

    @Override
    public Icon getFileIcon(String suffix) {
        Icon icon = iconMap.get(suffix);
        if (icon == null) {
            return iconMap.get(FILE_UNKNOWN);
        }
        return icon;
    }
}