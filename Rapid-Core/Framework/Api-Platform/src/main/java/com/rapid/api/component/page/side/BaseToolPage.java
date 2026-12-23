package com.rapid.api.component.page.side;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import androidx.annotation.Nullable;

import com.rapid.api.ext.PlatformFunction;

public abstract class BaseToolPage implements ToolPage, PlatformFunction {
    protected Context context;

    @Override
    public void attachContext(Context context) {
        this.context = context;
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

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {

    }

    public Context getContext() {
        return context;
    }

    public Activity getActivity() {
        return (Activity) context;
    }
}
