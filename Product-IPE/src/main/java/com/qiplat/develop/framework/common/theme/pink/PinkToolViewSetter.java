package com.qiplat.develop.framework.common.theme.pink;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.rapid.api.framework.common.theme.style.ToolViewSetter;

public class PinkToolViewSetter implements ToolViewSetter {

    @Override
    public void setIconView(ImageView view) {
        view.setColorFilter(PinkTheme.white);
    }

    @Override
    public void setTipTextView(TextView view) {
        view.setTextColor(PinkTheme.white);
    }

    @Override
    public void setContentView(View view) {
        view.setElevation(20);
    }
}
