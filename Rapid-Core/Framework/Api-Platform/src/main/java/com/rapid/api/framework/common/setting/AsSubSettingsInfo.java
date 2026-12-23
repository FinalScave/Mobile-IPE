package com.rapid.api.framework.common.setting;

import android.content.Context;

import androidx.annotation.StringRes;

/**
 * SettingsBuilder作为子设置项的描述信息，其中:
 * <ul>
 *     <li>{@link AsSubSettingsInfo#group} 为所在组别名称</li>
 *     <li>{@link AsSubSettingsInfo#name} 为子设置项名称</li>
 *     <li>{@link AsSubSettingsInfo#description} 为子设置项描述信息</li>
 * </ul>
 */
public class AsSubSettingsInfo {
    public final String group;
    public final String name;
    public final String description;

    public AsSubSettingsInfo(String group, String name, String description) {
        this.group = group;
        this.name = name;
        this.description = description;
    }

    public AsSubSettingsInfo(
            Context context,
            @StringRes int groupResId,
            @StringRes int nameResId,
            @StringRes int descResId
    ) {
        this.group = context.getString(groupResId);
        this.name = context.getString(nameResId);
        this.description = context.getString(descResId);
    }
}
