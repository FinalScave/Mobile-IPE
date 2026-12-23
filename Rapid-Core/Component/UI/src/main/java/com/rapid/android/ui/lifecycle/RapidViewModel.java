package com.rapid.android.ui.lifecycle;

import androidx.annotation.StringRes;
import androidx.lifecycle.ViewModel;

import com.rapid.api.Platform;
import com.rapid.api.ext.PlatformFunction;

public class RapidViewModel extends ViewModel implements PlatformFunction {
    public String getString(@StringRes int resId) {
        return Platform.getApplicationContext().getString(resId);
    }
}
