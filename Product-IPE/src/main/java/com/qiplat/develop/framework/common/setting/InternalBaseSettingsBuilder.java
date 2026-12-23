package com.qiplat.develop.framework.common.setting;

import android.content.Intent;

import androidx.annotation.Nullable;

import com.rapid.api.framework.common.setting.SettingsBuilder;
import com.qiplat.develop.framework.ExtObject;

public abstract class InternalBaseSettingsBuilder extends ExtObject implements SettingsBuilder {
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {

    }
}
