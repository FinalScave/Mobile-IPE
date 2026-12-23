package com.rapid.util.android;

import android.annotation.SuppressLint;
import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;

/**
 * Drawable创建器
 *
 * @author Scave
 */
public final class DrawableCreator {

    /**
     * 创建颜纯色图像
     * @param color 颜色值
     */
    public static Drawable createColor(int color) {
        ColorDrawable drawable = new ColorDrawable(color);
        return drawable;
    }

    /**
     * 创建指定大小的颜色图像
     * @param width 宽度
     * @param solidColor 颜色
     */
    public static Drawable createShape(int width, int solidColor) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setSize(width, 0);
        gradientDrawable.setColor(solidColor);
        return gradientDrawable;
    }

    /**
     * 创建指定大小的颜色图像
     * @param width 宽度
     * @param height 高度
     * @param solidColor 颜色
     */
    public static Drawable createShape(int width, int height, int solidColor) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setSize(width, height);
        gradientDrawable.setColor(solidColor);
        return gradientDrawable;
    }

    /**
     * 创建指定大小的颜色图像
     * @param radius 圆角
     * @param strokeWidth 边框宽度
     * @param strokeColor 边框颜色
     * @param solidColor 颜色
     */
    public static Drawable createShape(float radius, int strokeWidth, int strokeColor, int solidColor) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(radius);
        gradientDrawable.setStroke(strokeWidth, strokeColor);
        gradientDrawable.setColor(solidColor);
        return gradientDrawable;
    }

    /**
     * 创建指定大小的颜色图像
     * @param radii 圆角
     * @param strokeWidth 边框宽度
     * @param strokeColor 边框颜色
     * @param solidColor 颜色
     */
    public static Drawable createShape(float[] radii, int strokeWidth, int strokeColor, int solidColor) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadii(radii);
        gradientDrawable.setStroke(strokeWidth, strokeColor);
        gradientDrawable.setColor(solidColor);
        return gradientDrawable;
    }

    /**
     * 创建圆角形状
     * @param radius 圆角
     * @param solidColor 颜色
     */
    public static Drawable createRoundShape(float radius, int solidColor) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(radius);
        gradientDrawable.setColor(solidColor);
        return gradientDrawable;
    }

    /**
     * 创建圆角形状
     * @param radii 圆角
     * @param solidColor 颜色
     */
    public static Drawable createRoundShape(float[] radii, int solidColor) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadii(radii);
        gradientDrawable.setColor(solidColor);
        return gradientDrawable;
    }

    public static Drawable createBorderShape(float radius, int strokeWidth, int strokeColor) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(radius);
        gradientDrawable.setStroke(strokeWidth, strokeColor);
        return gradientDrawable;
    }

    public static Drawable createBorderShape(float[] radii, int strokeWidth, int strokeColor) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadii(radii);
        gradientDrawable.setStroke(strokeWidth, strokeColor);
        return gradientDrawable;
    }

    public static Drawable createRoundBorderShape(float radius, int solidColor, int strokeWidth, int strokeColor) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(radius);
        gradientDrawable.setStroke(strokeWidth, strokeColor);
        gradientDrawable.setColor(solidColor);
        return gradientDrawable;
    }

    public static Drawable createRoundBorderShape(float[] radii, int solidColor, int strokeWidth, int strokeColor) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadii(radii);
        gradientDrawable.setStroke(strokeWidth, strokeColor);
        gradientDrawable.setColor(solidColor);
        return gradientDrawable;
    }

    public static Drawable createRipple(int rippleColor) {
        ColorStateList colorList = ColorStateList.valueOf(rippleColor);
        RippleDrawable rippleDrawable = new RippleDrawable(colorList, null, null);
        return rippleDrawable;
    }

    @SuppressLint("NewApi")
    public static Drawable createRoundRipple(int solidColor, int rippleColor, float radius) {
        ColorStateList colorList = ColorStateList.valueOf(rippleColor);
        RippleDrawable rippleDrawable = new RippleDrawable(colorList, null, null);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(radius);
        gradientDrawable.setColor(solidColor);
        rippleDrawable.addLayer(gradientDrawable);
        return rippleDrawable;
    }

    @SuppressLint("NewApi")
    public static Drawable createRoundRipple(int solidColor, int rippleColor, float[] radii) {
        ColorStateList colorList = ColorStateList.valueOf(rippleColor);
        RippleDrawable rippleDrawable = new RippleDrawable(colorList, null, null);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadii(radii);
        gradientDrawable.setColor(solidColor);
        rippleDrawable.addLayer(gradientDrawable);
        return rippleDrawable;
    }

    @SuppressLint("NewApi")
    public static Drawable createRoundBorderRipple(
            int solidColor, int rippleColor,
            int strokeColor, int strokeWidth, float radius) {
        ColorStateList colorList = ColorStateList.valueOf(rippleColor);
        RippleDrawable rippleDrawable = new RippleDrawable(colorList, null, null);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(radius);
        gradientDrawable.setColor(solidColor);
        gradientDrawable.setStroke(strokeWidth, strokeColor);
        rippleDrawable.addLayer(gradientDrawable);
        return rippleDrawable;
    }

    @SuppressLint("NewApi")
    public static Drawable createRoundBorderRipple(
            int solidColor, int rippleColor,
            int strokeColor, int strokeWidth, float[] radii) {
        ColorStateList colorList = ColorStateList.valueOf(rippleColor);
        RippleDrawable rippleDrawable = new RippleDrawable(colorList, null, null);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadii(radii);
        gradientDrawable.setColor(solidColor);
        gradientDrawable.setStroke(strokeWidth, strokeColor);
        rippleDrawable.addLayer(gradientDrawable);
        return rippleDrawable;
    }

    public static Drawable createRoundClickDrawable(
            int solidColor1, float radius1, int solidColor2, float radius2) {
        StateListDrawable listDrawable = new StateListDrawable();

        GradientDrawable commonDrawable = new GradientDrawable();
        commonDrawable.setCornerRadius(radius1);
        commonDrawable.setColor(solidColor1);

        GradientDrawable pressedDrawable = new GradientDrawable();
        pressedDrawable.setCornerRadius(radius2);
        pressedDrawable.setColor(solidColor2);

        listDrawable.addState(new int[]{0}, commonDrawable);
        listDrawable.addState(new int[]{android.R.attr.state_pressed}, pressedDrawable);
        return listDrawable;
    }

    public static Drawable createRoundClickDrawable(
            int solidColor1, float[] radii1, int solidColor2, float[] radii2) {
        StateListDrawable listDrawable = new StateListDrawable();

        GradientDrawable commonDrawable = new GradientDrawable();
        commonDrawable.setCornerRadii(radii1);
        commonDrawable.setColor(solidColor1);

        GradientDrawable pressedDrawable = new GradientDrawable();
        pressedDrawable.setCornerRadii(radii2);
        pressedDrawable.setColor(solidColor2);

        listDrawable.addState(new int[]{0}, commonDrawable);
        listDrawable.addState(new int[]{android.R.attr.state_pressed}, pressedDrawable);
        return listDrawable;
    }

    public static Drawable createStateDrawable(
            int state1, Drawable drawable1, int state2, Drawable drawable2) {
        StateListDrawable listDrawable = new StateListDrawable();
        listDrawable.addState(new int[]{state1}, drawable1);
        listDrawable.addState(new int[]{state2}, drawable2);
        return listDrawable;
    }
}
