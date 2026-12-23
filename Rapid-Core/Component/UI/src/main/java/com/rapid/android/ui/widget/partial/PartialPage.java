package com.rapid.android.ui.widget.partial;

import android.content.Context;
import android.content.Intent;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;

import com.rapid.api.component.page.ActionablePage;
import com.rapid.api.component.widget.partial.PartialContainer;
import com.rapid.api.ext.PlatformFunction;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.theme.AppTheme;

public abstract class PartialPage implements com.rapid.api.component.widget.partial.PartialPage, ActionablePage, PlatformFunction {
    private Context context;

    public String getString(int resId) {
        return context.getString(resId);
    }

    public String getString(int resId, Object... args) {
        return context.getString(resId, args);
    }

    @Override
    public void attachContext(Context context) {
        this.context = context;
    }

    @Override
    public void onViewCreated(View view) {

    }

    @Override
    public void buildOn(PartialContainer container) {
        container.setPartialPage(this);
    }

    @Override
    public FragmentActivity requireActivity() {
        return (FragmentActivity) requireContext();
    }

    @Override
    public Context requireContext() {
        return context;
    }

    @Override
    public void onPause() {

    }

    @Override
    public void onStop() {

    }

    @Override
    public void onResume() {

    }

    @Override
    public void onDestroy() {
        this.context = null;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {

    }

    protected AppTheme getAppTheme() {
        return getService(CommonServiceKeys.APP_THEME).getTheme();
    }
}
