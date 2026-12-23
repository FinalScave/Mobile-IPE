package com.qiplat.open.ui.util;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.PointF;
import android.graphics.RectF;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.AttrRes;

public final class ViewUtils {

    public static void setBackgroundAttr(View view, @AttrRes int attr) {
        TypedValue typedValue = new TypedValue();
        view.getContext().getTheme().resolveAttribute(attr, typedValue, true);
        if (typedValue.resourceId != 0) {
            view.setBackgroundResource(typedValue.resourceId);
        } else {
            view.setBackgroundColor(typedValue.data);
        }
    }

    public static int getAttributeColor(Context context, @AttrRes int attr) {
        TypedValue typedValue = new TypedValue();
        context.getTheme().resolveAttribute(attr, typedValue, true);
        return typedValue.data;
    }

    public static Bitmap getScreenShots(Activity activity, boolean hasBar) {
        //获取当前窗口快照，相当于截屏
        View view = activity.getWindow().getDecorView();
        view.setDrawingCacheEnabled(true);
        view.buildDrawingCache(true);
        //原始图像
        Bitmap bitmap = view.getDrawingCache();
        if (!hasBar) {
            try {
                //除去状态栏、标题栏以及导航栏
                int statusBarHeight = DensityUtils.getStatusBarHeight(activity);
                int navigationBarHeight = DensityUtils.getNavigationBarHeight(activity);
                bitmap = Bitmap.createBitmap(bitmap, 0, statusBarHeight, bitmap.getWidth(), bitmap.getHeight() - statusBarHeight-navigationBarHeight);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            bitmap = Bitmap.createBitmap(bitmap);
        }
        view.destroyDrawingCache();
        return bitmap;
    }

    public static boolean isInViewRect(View view, float x, float y) {
        return getViewRect(view).contains(x, y);
    }

    public static boolean isInViewRect(View view, PointF point) {
        return getViewRect(view).contains(point.x, point.y);
    }

    public static RectF getViewRect(View view) {
        return new RectF(view.getX(), view.getY(), view.getX() + view.getWidth(), view.getY() + view.getHeight());
    }

    public static RectF getViewRectInRoot(View view, View root) {
        float left = view.getLeft() + view.getTranslationX();
        float top = view.getTop() + view.getTranslationY();
        View tmp = (View) view.getParent();
        while (tmp != null && tmp != root) {
            left += tmp.getLeft() + tmp.getTranslationX();
            top += tmp.getTop() + tmp.getTranslationY();
            tmp = (View) tmp.getParent();
        }
        return new RectF(left, top, left + view.getWidth(), top + view.getHeight());
    }
}
