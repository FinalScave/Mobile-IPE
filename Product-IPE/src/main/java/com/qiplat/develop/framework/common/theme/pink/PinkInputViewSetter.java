package com.qiplat.develop.framework.common.theme.pink;

import android.view.View;
import android.widget.Button;

import com.rapid.api.framework.common.theme.style.InputViewSetter;

public class PinkInputViewSetter implements InputViewSetter {
    @Override
    public void setCommitButton(Button view) {
        view.setBackgroundColor(PinkTheme.colorPrimary);
    }

    @Override
    public void setContentView(View view) {

    }
}
