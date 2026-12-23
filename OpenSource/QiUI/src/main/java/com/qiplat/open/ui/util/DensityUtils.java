package com.qiplat.open.ui.util;

import android.content.Context;
import android.content.res.Resources;

/**
 * @author haydar
 * 屏幕px,dp 转换工具
 * 如:根据手机的分辨率从 dp 的单位 转成为 px(像素)， px(像素) 的单位 转成为 dp， 获取屏幕宽度px，
 * 获取屏幕高度px,sp 转成为 px
 * @date 2021/10/30
 */
public class DensityUtils {
    /**
     * 根据手机的分辨率从 dp 的单位 转成为 px(像素)
     *
     * @param context 上下文
     * @param dpValue dp单位值
     * @return 转换后的px值
     */
    public static int dipToPx(Context context, float dpValue) {
        float scale = context.getApplicationContext().getResources().getDisplayMetrics().density;
        return (int) (dpValue * scale + 0.5f);
    }

    /**
     * 根据手机的分辨率从 px(像素) 的单位 转成为 dp
     *
     * @param context 上下文
     * @param pxValue px单位值
     * @return 转换后的dp值
     */
    public static float pxToDip(Context context, float pxValue) {
        float scale = context.getApplicationContext().getResources().getDisplayMetrics().density;
        return pxValue / scale + 0.5f;
    }

    /**
     * 获取屏幕宽度px
     *
     * @param context 上下文
     * @return 屏幕密度px值
     */
    public static int getDeviceWidthPX(Context context) {
        return context.getApplicationContext().getResources().getDisplayMetrics().widthPixels;
    }

    /**
     * 获取屏幕高度px
     *
     * @param context 上下文
     * @return 屏幕高度px
     */
    public static int getDeviceHeightPX(Context context) {
        return context.getApplicationContext().getResources().getDisplayMetrics().heightPixels;
    }

    /**
     * 获取状态栏高度
     */
    public static int getStatusBarHeight(Context context) {
        Resources resources = context.getResources();
        int resourceId = resources.getIdentifier("status_bar_height", "dimen", "android");
        return resources.getDimensionPixelSize(resourceId);
    }

    /**
     * 获取导航栏高度
     *
     * @param context .
     * @return .
     */
    public static int getNavigationBarHeight(Context context) {
        Resources resources = context.getResources();
        int rid = resources.getIdentifier("config_showNavigationBar", "bool", "android");
        if (rid != 0) {
            int resourceId = resources.getIdentifier("navigation_bar_height", "dimen", "android");
            return resources.getDimensionPixelSize(resourceId);
        }
        return 0;
    }

    /**
     * sp 转成为 px
     *
     * @param context 上下文
     * @param sp      sp值
     * @return 转换后的px值
     */
    public static int spToPx(Context context, int sp) {
        // metric 度量
        // density 密度
        float density = context.getResources().getDisplayMetrics().scaledDensity;
        return (int) (sp * density + 0.5f);
    }
}