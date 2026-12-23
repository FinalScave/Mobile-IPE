package com.qiplat.open.ui.widget.menu;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import java.util.Objects;

/**
 * 书契菜单项model
 * @author Scave
 */
public class QiMenuItem {

    private String id;
    private String title;
    private Drawable icon;
    private boolean enabled = true;

    public QiMenuItem(String title) {
        this.title = title;
    }

    public QiMenuItem(String title, Drawable icon) {
        this.title = title;
        this.icon = icon;
    }

    public QiMenuItem(String title, String id) {
        this.title = title;
        this.id = id;
    }

    public QiMenuItem(String title, Drawable icon, String id) {
        this.title = title;
        this.icon = icon;
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    /**
     * 获取菜单项标题
     * @return 标题文本
     */
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取菜单项图标
     * @return 图标Bitmap对象
     */
    public Drawable getIcon() {
        return icon;
    }

    public void setIcon(Drawable icon) {
        this.icon = icon;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof QiMenuItem)) return false;
        QiMenuItem item = (QiMenuItem) o;
        return Objects.equals(title, item.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title);
    }

    /**
     * 通过标题数组构建菜单项数组
     * @param titles 菜单项标题数组
     * @return TieMenuItem数组
     */
    public static QiMenuItem[] arrayOf(String[] titles) {
        QiMenuItem[] items = new QiMenuItem[titles.length];
        for (int i = 0; i < titles.length; i++) {
            items[i] = new QiMenuItem(titles[i]);
        }
        return items;
    }

    /**
     * 通过标题数组和图标数组构建菜单项
     * @param titles 菜单项数组
     * @param icons 菜单项图标数组
     * @return TieMenuItem数组
     */
    public static QiMenuItem[] arrayOf(String[] titles, Drawable[] icons) {
        QiMenuItem[] items = new QiMenuItem[titles.length];
        for (int i = 0; i < titles.length; i++) {
            if (i < icons.length) {
                items[i] = new QiMenuItem(titles[i], icons[i]);
            } else {
                items[i] = new QiMenuItem(titles[i]);
            }
        }
        return items;
    }

    /**
     * 通过标题数组和图标数组构建菜单项
     * @param titles 菜单项数组
     * @param icons 菜单项图标数组
     * @return TieMenuItem数组
     */
    public static QiMenuItem[] arrayOf(String[] titles, Drawable[] icons, String[] ids) {
        QiMenuItem[] items = new QiMenuItem[titles.length];
        for (int i = 0; i < titles.length; i++) {
            if (i < icons.length) {
                items[i] = new QiMenuItem(titles[i], icons[i], ids[i]);
            } else {
                items[i] = new QiMenuItem(titles[i], ids[i]);
            }
        }
        return items;
    }

    /**
     * 通过标题数组和图标数组构建菜单项
     * @param titles 菜单项数组
     * @param icons 菜单项图标数组
     * @return TieMenuItem数组
     */
    public static QiMenuItem[] arrayOf(String[] titles, Context context, int[] icons, String[] ids) {
        QiMenuItem[] items = new QiMenuItem[titles.length];
        for (int i = 0; i < titles.length; i++) {
            if (i < icons.length) {
                items[i] = new QiMenuItem(titles[i], ContextCompat.getDrawable(context, icons[i]), ids[i]);
            } else {
                items[i] = new QiMenuItem(titles[i], ids[i]);
            }
        }
        return items;
    }
}