package com.rapid.api.graphics.icon;

import android.graphics.drawable.Drawable;

public class DrawableIcon implements Icon {
    private final Drawable drawable;

    public DrawableIcon(Drawable drawable) {
        this.drawable = drawable;
    }

    @Override
    public Drawable getDrawable() {
        return drawable;
    }

    @Override
    public Drawable newDrawable() {
        //Resources resources = QiCore.getInstance().getActivity().getResources();
        return drawable.getConstantState().newDrawable();
    }
}
