package com.rapid.api.component;

import android.content.Intent;

import com.rapid.api.component.page.ActivityResultCallback;
import com.rapid.api.component.widget.selector.FileSelector;
import com.rapid.api.ext.file.FileSuffixes;
import com.rapid.api.framework.common.intent.IntentKeys;
import com.rapid.api.framework.common.intent.RequestCode;

/**
 * 快捷操作接口
 */
public interface QuickOperator {
    /**
     * 跳转至控制台运行界面
     *
     * @param command 命令行
     */
    void openConsole(String command);

    /**
     * 跳转至选择文件界面选择文件
     * 跳转文件选择界面的文件数据键名为"path"{@link IntentKeys#FILE_SELECTION_RESULT}
     * 常见的文件后缀名{@link FileSuffixes}
     * 选择文件的请求码{@link RequestCode#SELECT_FILE}
     *
     * @param suffixes 文件后缀
     * @param callback 选择文件回调
     */
    void openFileSelector(String[] suffixes, FileSelector.FileCallback callback);

    /**
     * 跳转至选择文件界面选择文件
     * 跳转文件选择界面的文件数据键名为"path"{@link IntentKeys#FILE_SELECTION_RESULT}
     * 常见的文件后缀名{@link FileSuffixes}
     * 选择文件的请求码{@link RequestCode#SELECT_FILE}
     *
     * @param suffixes 文件后缀
     * @param mode     文件选择模式，分为文件模式和文件夹模式 {@link IntentKeys#FILE_SELECTION_MODE_FILE_ONLY}, {@link IntentKeys#FILE_SELECTION_MODE_DIR_ONLY}
     * @param callback 选择文件回调
     */
    void openFileSelector(String[] suffixes, int mode, FileSelector.FileCallback callback);

    /**
     * 跳转至浏览器界面
     *
     * @param url 网址
     */
    void openBrowser(String url);

    /**
     * 快捷的 startActivityForResult，不关心当前是哪个Activity
     * @param intent 启动信息
     * @param requestCode 请求码
     * @param callback 回调
     */
    void startActivityForResult(Intent intent, int requestCode, ActivityResultCallback callback);

    /**
     * 打开指定设置页面
     * @param id 设置页面ID
     */
    void openSettingsPage(String id);
}
