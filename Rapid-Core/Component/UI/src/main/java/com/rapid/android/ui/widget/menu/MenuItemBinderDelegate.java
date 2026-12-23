package com.rapid.android.ui.widget.menu;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.qiplat.open.ui.widget.menu.MenuItemBinder;
import com.qiplat.open.ui.widget.menu.QiMenuItem;

public class MenuItemBinderDelegate implements MenuItemBinder {
    private final com.rapid.api.component.widget.menu.MenuItemBinder delegate;

    public MenuItemBinderDelegate(com.rapid.api.component.widget.menu.MenuItemBinder delegate) {
        this.delegate = delegate;
    }

    @Override
    public View getRootView(@NonNull Context context) {
        return delegate.getRootView(context);
    }

    @Override
    public TextView getTitleView() {
        return delegate.getTitleView();
    }

    @Override
    public ImageView getIconView() {
        return delegate.getIconView();
    }

    @Override
    public View getIconRootView() {
        return delegate.getIconRootView();
    }

    @Override
    public void onBindItem(QiMenuItem item, View contentView) {
        // do nothing
    }
}
