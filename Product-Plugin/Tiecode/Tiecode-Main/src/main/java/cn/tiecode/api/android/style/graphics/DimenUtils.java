package cn.tiecode.api.android.style.graphics;

import android.content.Context;

import com.qiplat.open.ui.util.DensityUtils;

public class DimenUtils {
    public static int getDimen(Context context, String value) {
        if (value == null) {
            return 0;
        }
        if (value.endsWith("dp")) {
            int num = Integer.parseInt(value.substring(0, value.length() - 2));
            return DensityUtils.dipToPx(context, num);
        }
        if (value.endsWith("px")) {
            int num = Integer.parseInt(value.substring(0, value.length() - 2));
            return num;
        }
        int num = Integer.parseInt(value);
        return num;
    }
}
