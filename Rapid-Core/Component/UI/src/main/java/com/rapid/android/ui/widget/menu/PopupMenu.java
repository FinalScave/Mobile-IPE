package com.rapid.android.ui.widget.menu;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.qiplat.open.ui.widget.menu.QiMenuItem;
import com.qiplat.open.ui.widget.menu.QiPopupMenu;
import com.rapid.api.Platform;
import com.rapid.api.component.widget.menu.Menu;
import com.rapid.api.component.widget.menu.MenuItem;
import com.rapid.api.component.widget.menu.MenuItemBinder;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.theme.AppTheme;
import com.rapid.api.framework.common.theme.AppThemeService;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单
 *
 * @author Scave
 */
public class PopupMenu extends QiPopupMenu implements Menu {

    public PopupMenu(@NonNull Context context) {
        super(context);
        setMenuItemLayout(new DefaultLayout() {
            @Override
            public void onBindItem(QiMenuItem item, View contentView) {
                AppThemeService themeProvider = Platform.getService(CommonServiceKeys.APP_THEME);
                AppTheme appTheme = themeProvider.getTheme();
                if (item.isEnabled()) {
                    contentView.setClickable(false);
                    getTitleView().setTextColor(appTheme.getColor(AppTheme.COLOR_TEXT_PRIMARY));
                } else {
                    contentView.setClickable(true);
                    getTitleView().setTextColor(appTheme.getColor(AppTheme.COLOR_TEXT_SECONDARY));
                }
            }
        });
    }

    @Override
    public void setMenuItemLayout(MenuItemBinder itemBinder) {
        super.setMenuItemLayout(new MenuItemBinderDelegate(itemBinder));
    }

    @Override
    public Menu addMenuItem(MenuItem item) {
        super.addItem(new MenuItemDelegate(item));
        return this;
    }

    @Override
    public Menu setMenuItems(List<? extends MenuItem> items) {
        List<QiMenuItem> wrappers = new ArrayList<>();
        for (MenuItem item : items) {
            wrappers.add(new MenuItemDelegate(item));
        }
        super.setItems(wrappers);
        return this;
    }

    @Override
    public Menu setMenuItems(MenuItem[] items) {
        QiMenuItem[] wrappers = new QiMenuItem[items.length];
        for (int i = 0; i < items.length; i++) {
            MenuItem item = items[i];
            wrappers[i] = new MenuItemDelegate(item);
        }
        super.setItems(wrappers);
        return this;
    }

    @Override
    public void removeMenuItem(int index) {
        super.removeItem(index);
    }

    @Override
    public Iterable<MenuItem> getMenuItems() {
        Iterable<QiMenuItem> items = super.getItems();
        List<MenuItem> result = new ArrayList<>();
        for (QiMenuItem item : items) {
            result.add((MenuItem) item);
        }
        return result;
    }

    @Override
    public MenuItem getMenuItem(int index) {
        QiMenuItem item = super.getItem(index);
        return (MenuItem) item;
    }

    @Override
    public Menu setOnMenuItemClickListener(Menu.OnMenuItemClickListener listener) {
        super.setOnMenuItemClickListener(item -> {
            listener.onMenuItemClick((MenuItem) item);
        });
        return this;
    }
}
