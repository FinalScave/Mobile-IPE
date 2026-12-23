package com.rapid.util.android.layout;

import android.view.View;
import android.widget.LinearLayout;

public class LayoutInLinear extends AbstractLayout<LinearLayout.LayoutParams> {
    protected LayoutInLinear(View view) {
        super(view);
    }

    public LayoutInLinear weight(float weight) {
        params.weight = weight;
        return this;
    }

}
