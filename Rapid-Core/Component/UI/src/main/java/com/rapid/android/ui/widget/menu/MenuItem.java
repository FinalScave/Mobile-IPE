package com.rapid.android.ui.widget.menu;

import android.graphics.drawable.Drawable;

import com.qiplat.open.ui.widget.menu.QiMenuItem;
import com.rapid.framework.action.menu.MenuAction;

import java.util.ArrayList;
import java.util.List;

/**
 * 书契菜单项model
 * @author Scave
 */
public final class MenuItem extends QiMenuItem implements com.rapid.api.component.widget.menu.MenuItem {
    public MenuItem(String title) {
        super(title);
    }

    public MenuItem(String title, Drawable icon) {
        super(title, icon);
    }

    public MenuItem(String title, String id) {
        super(title, id);
    }

    public MenuItem(String title, Drawable icon, String id) {
        super(title, icon, id);
    }

    public static MenuItem fromAction(MenuAction<?> action) {
        MenuItem item = new MenuItem(action.getTitle(), action.getIcon(), action.getId());
        return item;
    }

    public static MenuItem[] fromActions(MenuAction<?>[] actions) {
        MenuItem[] result = new MenuItem[actions.length];
        for (int i = 0; i < actions.length; i++) {
            result[i] = fromAction(actions[i]);
        }
        return result;
    }

    public static List<MenuItem> fromActions(List<? extends MenuAction<?>> actions) {
        List<MenuItem> result = new ArrayList<>();
        for (int i = 0; i < actions.size(); i++) {
            result.add(fromAction(actions.get(i)));
        }
        return result;
    }
}