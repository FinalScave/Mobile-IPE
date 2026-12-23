package com.qiplat.open.ui.widget.input;

import android.content.Context;
import android.content.res.ColorStateList;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.widget.ImageViewCompat;

import com.qiplat.open.ui.R;
import com.qiplat.open.ui.util.DensityUtils;

public class QiTextArrowButton extends LinearLayout {
    private TextView titleView;
    private ImageView rightImageView;

    public QiTextArrowButton(Context context) {
        this(context, null);
    }

    public QiTextArrowButton(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public QiTextArrowButton(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public void setTitle(CharSequence title) {
        titleView.setText(title);
    }

    public void setTitle(@StringRes int resId) {
        titleView.setText(resId);
    }

    public void setIcon(@DrawableRes int resId) {
        rightImageView.setImageResource(resId);
    }

    private void initView(Context context) {
        setBackgroundResource(R.drawable.bac_text_arrow_button);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER);
        int dp4 = DensityUtils.dipToPx(context, 4);
        setPadding(dp4, 0, dp4, 0);

        this.titleView = new AppCompatTextView(context);
        titleView.setTextSize(14f);
        titleView.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        titleView.setMaxEms(9);
        addView(titleView);

        this.rightImageView = new AppCompatImageView(context);
        rightImageView.setImageResource(R.drawable.ic_text_arrow_button);
        //ImageViewCompat.setImageTintList(rightImageView, ColorStateList.valueOf(0XFF8CF1D8));
        ImageViewCompat.setImageTintList(rightImageView, ColorStateList.valueOf(0xff7ba4f6));
        int dp18 = DensityUtils.dipToPx(context, 18);
        int dp3 = DensityUtils.dipToPx(context, 3);
        LayoutParams params = new LayoutParams(dp18, dp18);
        params.leftMargin = dp3;
        addView(rightImageView, params);
    }
}
