package com.rapid.api.graphics.icon;

import android.graphics.drawable.Drawable;

public class NullIcon implements Icon {
    public final static NullIcon INSTANCE = new NullIcon();

    @Override
    public Drawable getDrawable() {
        return null;
    }

    @Override
    public Drawable newDrawable() {
        return null;
    }
}
