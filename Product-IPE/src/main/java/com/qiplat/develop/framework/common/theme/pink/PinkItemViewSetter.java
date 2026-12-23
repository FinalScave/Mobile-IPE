package com.qiplat.develop.framework.common.theme.pink;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.rapid.api.framework.common.theme.style.ItemViewSetter;
import com.qiplat.open.ui.util.DensityUtils;

public class PinkItemViewSetter implements ItemViewSetter {

    @Override
    public void setContentView(View view) {
        view.setTranslationZ(DensityUtils.dipToPx(view.getContext(), 12));
    }

    @Override
    public void setPrimaryTextView(TextView view) {

    }

    @Override
    public void setSecondaryTextView(TextView view) {

    }

    @Override
    public void setSmallTextView(TextView view) {

    }

    @Override
    public void setPrimaryIconView(ImageView view) {

    }

    @Override
    public void setSecondaryIconView(ImageView view) {

    }
}
