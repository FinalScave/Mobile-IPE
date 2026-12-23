package com.rapid.android.ui.app;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.rapid.android.ui.R;
import com.rapid.api.component.page.ActionablePage;
import com.rapid.api.ext.PlatformFunction;
import com.rapid.api.framework.common.theme.AppTheme;

public abstract class SimpleActivity extends AppCompatActivity
        implements ActionablePage, PlatformFunction {
    private final AndroidRapidDelegate delegate;
    protected AppTheme appTheme;

    public SimpleActivity() {
        this.delegate = new AndroidRapidDelegate(this);
    }

    @Override
    public void recreate() {
        Intent intent = new Intent(this, this.getClass());
        this.startActivity(intent);
        this.overridePendingTransition(R.anim.window_fade_in, R.anim.window_fade_out);
        this.finish();
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        delegate.updateCurrentActivity();
        super.onCreate(savedInstanceState);
        this.appTheme = getAppThemeService().getTheme();
        delegate.invokeOnCreate(savedInstanceState, appTheme);
    }

    @Override
    protected void onResume() {
        super.onResume();
        delegate.invokeOnResume();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        delegate.detach();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        delegate.invokeOnActivityResult(requestCode, resultCode, data);
    }
}