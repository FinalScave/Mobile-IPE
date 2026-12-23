package com.rapid.api.framework.common.setting;

import android.content.Intent;

import androidx.annotation.Nullable;

import com.rapid.api.component.page.setting.SettingsPage;
import com.rapid.framework.Disposable;

/**
 * 设置界面构建接口
 */
public interface SettingsBuilder extends Disposable {
    String ID_ROOT = "ID_ROOT";
    String ID_APPEARANCE = "ID_APPEARANCE";
    String ID_EDITOR = "ID_EDITOR";
    String ID_ABOUT = "ID_ABOUT";

    /**
     * 当前当前构建器的父ID，该构建器构建的设置项将会处于指定父设置项的子级
     */
    String getParentId();

    /**
     * 当前设置项构建器的ID
     */
    String getId();

    /**
     * 作为子设置项的信息，如果子设置项信息不为空，该设置项会被添加到指定组别，
     * 在用户点击该设置项后会进入单独的设置界面，并调用build方法构建设置页面，子设置项信息说明如下：
     * <ul>
     *     <li>{@link AsSubSettingsInfo#group} 为所在组别名称</li>
     *     <li>{@link AsSubSettingsInfo#name} 为子设置项名称</li>
     *     <li>{@link AsSubSettingsInfo#description} 为子设置项描述信息</li>
     * </ul>
     * @return 作为子设置项的描述信息
     */
    AsSubSettingsInfo getAsSubSettingsInfo();

    /**
     * 构建设置页面
     * @param settingsPage 当前设置页面
     */
    void build(SettingsPage settingsPage);

    /**
     * startActivity回调
     * @param requestCode 请求码
     * @param resultCode 结果码
     * @param data 数据信息
     */
    void onActivityResult(int requestCode, int resultCode, @Nullable Intent data);
}
