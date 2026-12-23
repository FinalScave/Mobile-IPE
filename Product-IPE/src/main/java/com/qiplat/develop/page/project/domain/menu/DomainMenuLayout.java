package com.qiplat.develop.page.project.domain.menu;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.qiplat.develop.R;
import com.rapid.api.component.widget.menu.MenuItemBinder;

public class DomainMenuLayout implements MenuItemBinder {

    private View rootView;

    @Override
    public View getRootView(@NonNull Context context) {
        this.rootView = LayoutInflater.from(context).inflate(R.layout.item_domain_menu_binder, null);
        return rootView;
    }

    @Override
    public TextView getTitleView() {
        return rootView.findViewById(R.id.code_menu_title);
    }

    @Override
    public ImageView getIconView() {
        return rootView.findViewById(R.id.code_menu_icon);
    }

    @Override
    public View getIconRootView() {
        return rootView.findViewById(R.id.code_menu_icon_root);
    }
}