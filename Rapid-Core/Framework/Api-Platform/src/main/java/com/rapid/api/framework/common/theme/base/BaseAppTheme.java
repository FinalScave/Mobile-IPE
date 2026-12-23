package com.rapid.api.framework.common.theme.base;

import android.app.Activity;
import android.util.SparseIntArray;
import android.util.TypedValue;

import com.rapid.api.framework.common.CommonDataKeys;
import com.rapid.api.framework.common.theme.AppTheme;
import com.rapid.framework.Rapid;
import com.rapid.framework.annotation.Unstable;

@Unstable("Wait for new ui")
public abstract class BaseAppTheme implements AppTheme {

    private SparseIntArray colorArray = new SparseIntArray();

    public void putColor(int attr, int color) {
        colorArray.put(attr, color);
    }

    @Override
    public int getColor(int attr) {
        return getColor(attr, 0);
    }

    @Override
    public int getColor(int attr, int defaultColor) {
        int color = colorArray.get(attr);
        if (color == 0) {
            try {
                TypedValue typedValue = new TypedValue();
                Activity activity = Rapid.getInstance().getData(CommonDataKeys.ACTIVITY);
                activity.getTheme().resolveAttribute(attr, typedValue, true);
                color = typedValue.data;
            } catch (Exception ignore) {
            }
        }
        if (color == 0) {
            color = defaultColor;
        }
        return color;
    }
}
