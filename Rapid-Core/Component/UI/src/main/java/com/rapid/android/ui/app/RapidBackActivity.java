package com.rapid.android.ui.app;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.IdRes;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.qiplat.open.ui.app.QiBackActivity;
import com.rapid.android.ui.lifecycle.AbsLiveData;
import com.rapid.android.ui.widget.partial.PartialManager;
import com.rapid.api.component.page.ActionablePage;
import com.rapid.api.component.widget.partial.PartialContainer;
import com.rapid.api.component.widget.partial.PartialPage;
import com.rapid.api.ext.PlatformFunction;
import com.rapid.api.framework.common.theme.AppTheme;

/**
 * 带返回按键的Activity基类
 */
public abstract class RapidBackActivity extends QiBackActivity
        implements ActionablePage, PlatformFunction {
    private final AndroidRapidDelegate delegate;
    private com.rapid.api.component.widget.partial.PartialManager partialManager;
    protected AppTheme appTheme;
    protected ViewModelProvider viewModelProvider;

    public RapidBackActivity() {
        this.delegate = new AndroidRapidDelegate(this);
    }

    public void buildPartial(@IdRes int containerId, PartialPage page) {
        buildPartial(findViewById(containerId), page);
    }

    public void buildPartial(PartialContainer container, PartialPage page) {
        partialManager.createPartialPage(container, page);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        delegate.updateCurrentActivity();
        this.viewModelProvider = new ViewModelProvider(this, AndroidRapidDelegate.RAPID_VM_FACTORY);
        super.onCreate(savedInstanceState);
        this.partialManager = new PartialManager();
        this.appTheme = getAppThemeService().getTheme();
        delegate.invokeOnCreate(savedInstanceState, appTheme);
    }

    @Override
    protected void onResume() {
        super.onResume();
        partialManager.onResume();
        delegate.invokeOnResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        partialManager.onPause();
    }

    @Override
    protected void onStop() {
        super.onStop();
        partialManager.onStop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        delegate.detach();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        partialManager.onActivityResult(requestCode, resultCode, data);
        delegate.invokeOnActivityResult(requestCode, resultCode, data);
    }

    public <VM extends ViewModel> VM getViewModel(Class<VM> vmClass) {
        return viewModelProvider.get(vmClass);
    }

    protected <T> void withState(AbsLiveData<T> liveData, Observer<T> observer) {
        liveData.observe(this, observer);
    }
}