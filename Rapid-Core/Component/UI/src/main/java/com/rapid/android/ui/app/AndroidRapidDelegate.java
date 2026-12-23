package com.rapid.android.ui.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.rapid.api.Platform;
import com.rapid.api.component.page.ActivityResultCallback;
import com.rapid.api.component.widget.selector.FileSelector;
import com.rapid.api.ext.app.CallbackContext;
import com.rapid.api.framework.common.CommonDataKeys;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.intent.IntentKeys;
import com.rapid.api.framework.common.intent.RequestCode;
import com.rapid.api.framework.common.theme.AppTheme;
import com.rapid.framework.Rapid;
import com.rapid.framework.extension.assembly.Assembly;
import com.rapid.util.android.StatusBarUtils;

final class AndroidRapidDelegate {
    public final static ViewModelProvider.Factory RAPID_VM_FACTORY = new ViewModelProvider.Factory() {
        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return Assembly.newObject(modelClass);
        }
    };
    private Activity activity;
    private AppTheme appTheme;

    public AndroidRapidDelegate(Activity activity) {
        this.activity = activity;
    }

    void updateCurrentActivity() {
        injectActivityToPlatform(activity);
    }

    void invokeOnCreate(@Nullable Bundle savedInstanceState, AppTheme appTheme) {
        this.appTheme = appTheme;
        StatusBarUtils.setStatusBarDarkTheme(activity, appTheme.isDarkStatusBar());
        int statusBarColor = appTheme.getColor(AppTheme.COLOR_STATUS_BAR);
        if (statusBarColor != 0) {
            StatusBarUtils.setStatusBarColor(activity, statusBarColor);
        }
    }

    void invokeOnResume() {
        injectActivityToPlatform(activity);
        AppTheme currentTheme = Platform.getService(CommonServiceKeys.APP_THEME).getTheme();
        if (appTheme != currentTheme) {
            activity.recreate();
        }
    }

    void invokeOnActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        injectActivityToPlatform(activity);
        if (requestCode == RequestCode.SELECT_FILE) {
            String path = null;
            if (data != null) {
                path = data.getStringExtra(IntentKeys.FILE_SELECTION_RESULT);
            }
            CallbackContext.getInstance().dispatch(
                    FileSelector.FileCallback.class,
                    CallbackContext.TAG_FILE_RESULT,
                    null,
                    path
            );
        } else {
            CallbackContext.getInstance().dispatch(
                    ActivityResultCallback.class,
                    CallbackContext.TAG_ACTIVITY_RESULT,
                    activity,
                    requestCode,
                    resultCode,
                    data
            );
        }
    }

    void injectActivityToPlatform(Activity activity) {
        Rapid.getInstance().putWeakData(CommonDataKeys.ACTIVITY, activity);
    }

    void detach() {
        this.activity = null;
    }
}
