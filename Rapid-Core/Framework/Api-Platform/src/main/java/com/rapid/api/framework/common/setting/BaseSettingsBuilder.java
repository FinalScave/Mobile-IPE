package com.rapid.api.framework.common.setting;

import android.content.Intent;

import androidx.annotation.Nullable;

import com.rapid.api.ext.framework.BaseObject;

/**
 * 基础设置页面构建器
 */
public abstract class BaseSettingsBuilder extends BaseObject implements SettingsBuilder {
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {

    }
}
