package cn.tiecode.android.layout.util;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Resources;
import android.os.Build;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.WindowManager;

/**
 * 屏幕工具
 * @author Scave
 */
public final class ScreenUtils {

    public static int getScreenWidth(Context context) {
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        DisplayMetrics outMetrics = new DisplayMetrics();
        wm.getDefaultDisplay().getRealMetrics(outMetrics);
        return outMetrics.widthPixels;
    }

    public static int getScreenHeight(Context context) {
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        DisplayMetrics outMetrics = new DisplayMetrics();
        wm.getDefaultDisplay().getRealMetrics(outMetrics);
        return outMetrics.heightPixels;
    }

    public static int getScreenHeightExcludeNavBarAndStatusBar(Context context) {
        if (!isNavBarVisible(context)) {
            return getScreenHeight(context) - getStatusBarHeight(context);
        }
        DisplayMetrics outMetrics = new DisplayMetrics();
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        wm.getDefaultDisplay().getMetrics(outMetrics);
        int heightPixel = outMetrics.heightPixels;
        int statusBarHeight = getStatusBarHeight(context);
        if (Build.MANUFACTURER.equals("Xiaomi") && Settings.Global.getInt(context.getContentResolver(), "force_fsg_nav_bar", 0) != 0) {
            return heightPixel + getNavBarHeight(context) - statusBarHeight;
        }
        if (getNavBarHeight(context) + heightPixel < getScreenHeight(context)) {
            heightPixel =  heightPixel + statusBarHeight;
        }
        return heightPixel - statusBarHeight;

    }

    public static int getScreenHeightExcludeNavBar(Context context) {
        if (!isNavBarVisible(context)) {
            return getScreenHeight(context);
        }
        DisplayMetrics outMetrics = new DisplayMetrics();
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        wm.getDefaultDisplay().getMetrics(outMetrics);
        int heightPixel = outMetrics.heightPixels;
        if (Build.MANUFACTURER.equals("Xiaomi") && Settings.Global.getInt(context.getContentResolver(), "force_fsg_nav_bar", 0) != 0) {
            heightPixel += getNavBarHeight(context);
        }
        if (getNavBarHeight(context) + heightPixel < getScreenHeight(context)) {
            return heightPixel + getStatusBarHeight(context);
        }
        return heightPixel;
    }

    public static boolean isNavBarVisible(Context context) {
        if (Build.MANUFACTURER.equals("Xiaomi") && Settings.Global.getInt(context.getContentResolver(), "force_fsg_nav_bar", 0) != 0) {
            return false;
        }
        DisplayMetrics outMetrics = new DisplayMetrics();
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        wm.getDefaultDisplay().getRealMetrics(outMetrics);
        int height1 = outMetrics.heightPixels;
        wm.getDefaultDisplay().getMetrics(outMetrics);
        if ((height1 - outMetrics.heightPixels) - getStatusBarHeight(context) > 0) {
            return true;
        }
        return false;
    }

    public static int getNavBarHeight(Context context) {
        Resources resources = context.getResources();
        return resources.getDimensionPixelSize(resources.getIdentifier("navigation_bar_height", "dimen", "android"));
    }

    @SuppressLint("PrivateApi")
    public static int getStatusBarHeight(Context context) {
        if (Build.VERSION.SDK_INT < 29) {
            try {
                Class<?> clazz = Class.forName("com.android.internal.R$dimen");
                return context.getResources().getDimensionPixelSize(Integer.parseInt(clazz.getField("status_bar_height").get(clazz.newInstance()).toString()));
            } catch (Exception e) {
                e.printStackTrace();
                return 0;
            }
        } else {
            Resources resources = context.getResources();
            return resources.getDimensionPixelSize(resources.getIdentifier("status_bar_height", "dimen", "android"));
        }

    }
}
