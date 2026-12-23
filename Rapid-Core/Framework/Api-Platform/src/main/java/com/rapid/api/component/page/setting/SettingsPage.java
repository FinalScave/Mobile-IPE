package com.rapid.api.component.page.setting;

import android.content.Context;

import androidx.annotation.StringRes;

import com.rapid.api.component.page.AnimBackActionablePage;
import com.rapid.api.component.widget.item.ISettingGroupView;

/**
 * 设置页面接口
 * @author Scave
 */
public interface SettingsPage extends AnimBackActionablePage {
    /**
     * 添加一个设置项组别，如果组别已存在，则不重复添加
     * @param groupName 组别名称
     * @return ISettingGroupView实例
     */
    ISettingGroupView getOrAddSettingGroup(String groupName);

    /**
     * 添加一个设置项组别，如果组别已存在，则不重复添加
     * @param context 上下文，如果为插件，则传入插件的Context
     * @param groupName 组别名称文本资源
     * @return ISettingGroupView实例
     */
    ISettingGroupView getOrAddSettingGroup(Context context, @StringRes int groupName);
}
