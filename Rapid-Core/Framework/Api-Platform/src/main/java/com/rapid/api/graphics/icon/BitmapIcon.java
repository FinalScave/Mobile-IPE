package com.rapid.api.graphics.icon;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;

import com.rapid.api.framework.common.CommonDataKeys;
import com.rapid.framework.Rapid;

public class BitmapIcon extends DrawableIcon {

    public BitmapIcon(Bitmap bitmap) {
        super(
                new BitmapDrawable(
                        Rapid.getInstance().getData(CommonDataKeys.ACTIVITY).getResources(),
                        bitmap
                )
        );
    }
}
