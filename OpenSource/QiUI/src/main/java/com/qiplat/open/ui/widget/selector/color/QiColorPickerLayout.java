package com.qiplat.open.ui.widget.selector.color;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.ViewGroup;

public class QiColorPickerLayout extends ViewGroup
        implements ColorView.OnColorChangedListener, AlphaView.OnAlphaChangedListener,
        QiColorPickerView.OnSVChangedListener {
    private final QiColorPickerView pickerView;
    private final ColorView colorView;
    private final AlphaView alphaView;
    private float h, s, v;
    private int alpha;
    private final TestView showView;
    private int initColor;

    public QiColorPickerLayout(Context context) {
        this(context, null);
    }

    public QiColorPickerLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        s = 1f;
        v = 1f;
        alpha = 255;
        pickerView = new QiColorPickerView(context, attrs);
        colorView = new ColorView(context, attrs);
        alphaView = new AlphaView(context, attrs);
        showView = new TestView(context, attrs);
        colorView.setOnColorChangedListener(this);
        alphaView.setOnAlphaChangedListener(this);
        pickerView.setOnSVChangedListener(this);
        addView(pickerView);
        addView(colorView);
        addView(alphaView);
        addView(showView);
        initColor = 0;
    }

    @Override
    protected void onLayout(boolean p1, int l, int t, int r, int b) {
        int w = r - l;
        int h = b - t;
        w = Math.min(w, h);
        int w1 = w / 20;
        margin = w1 / 3;
        int m = margin;
        int w17 = w1 * 17;
        int w18 = w1 * 18;
        int w19 = w1 * 19;
        pickerView.layout(l + w1 - m, t + w1 - m, l + w17 + m, t + w17 + m);
        colorView.layout(l + w18 - m, t + w1 - m, l + w19 + m, t + w17 + m);
        alphaView.layout(l + w1 - m, t + w18 - m, l + w19 + m, t + w19 + m);
        showView.layout(l + w1, t + w, l + w19, t + w + w1);
        alpha = Color.alpha(initColor);
        int red = Color.red(initColor);
        int green = Color.green(initColor);
        int blue = Color.blue(initColor);
        float[] hsv = new float[3];
        Color.RGBToHSV(red, green, blue, hsv);
        this.h = hsv[0];
        s = hsv[1];
        v = hsv[2];
        onColorChanged(this.h);
        showView.setInitColor(initColor);
        colorView.setHue(this.h);
        pickerView.setSV(s, v);
        alphaView.setColorAlpha(alpha);
    }

    @Override
    public void onColorChanged(float h) {
        this.h = h;
        pickerView.setColor(h);
        alphaView.setColor(h);
        changeColor();
    }

    @Override
    public void OnAlphaChanged(float alpha) {
        this.alpha = (int) alpha;
        changeColor();
    }

    public void setColor(int color) {
        initColor = color;
    }

    @Override
    public void onSVChanged(float saturation, float value) {
        this.s = saturation;
        this.v = value;
        changeColor();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int widthAllowed = MeasureSpec.getSize(widthMeasureSpec) - getPaddingLeft() - getPaddingRight();
        int heightAllowed =
                MeasureSpec.getSize(heightMeasureSpec) - getPaddingBottom() - getPaddingTop();
        int w = Math.min(widthAllowed, heightAllowed);
        int h = w + w / 10;
        setMeasuredDimension(w, h);
    }

    private void changeColor() {
        int color = getColor();
        showView.setColor(color);
    }

    public int getColor() {
        return Color.HSVToColor(alpha, new float[]{h, s, v});
    }

    public static final Paint label;
    public static final int size = 4;
    public static int margin;

    static {
        label = new Paint();
        label.setColor(0xff000000);
        label.setStrokeWidth(size);
        label.setStyle(Paint.Style.STROKE);
        label.setAntiAlias(true);
    }
}
