package com.qiplat.open.ui.widget.selector.color;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/**
 * 颜色拖动选择视图
 */
public class ColorView extends View {

    private final Paint mPaint;
    private float touchY;
    private OnColorChangedListener listener;

    public ColorView(Context context) {
        this(context, null);
    }

    public ColorView(Context context, AttributeSet attrs) {
        super(context, attrs);
        mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        touchY = 0;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        int[] mCircleColors = new int[h];
        float hue = 0f;
        float ss = 360f / h;
        for (int i = 0; i < h; i++) {
            mCircleColors[i] = Color.HSVToColor(new float[]{hue, 1f, 1f});
            hue += ss;
        }
        Shader shader = new LinearGradient(0, 0, 0, h, mCircleColors, null, Shader.TileMode.MIRROR);
        mPaint.setShader(shader);
        super.onSizeChanged(w, h, oldw, oldh);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float margin = QiColorPickerLayout.margin;
        float width = getWidth() - margin;
        float height = getHeight() - margin;
        if (touchY == 0) {
            touchY = margin;
        }
        canvas.drawRect(margin, margin, width, height, mPaint);
        canvas.drawRect(margin, touchY - QiColorPickerLayout.size, width, touchY + QiColorPickerLayout.size, QiColorPickerLayout.label);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        touchY = event.getY();
        float margin = QiColorPickerLayout.margin;
        float height = getHeight() - margin;
        if (touchY < margin) {
            touchY = margin;
        }
        if (touchY > height) {
            touchY = height;
        }
        float color = (touchY - margin) / (height - margin);
        if (listener != null) {
            listener.onColorChanged(color * 360f);
        }
        invalidate();
        return true;
    }

    /**
     * 设置色调
     * @param hue 色调
     */
    public void setHue(float hue) {
        float margin = QiColorPickerLayout.margin;
        float hh = getHeight() - margin * 2;
        touchY = margin + hh * (hue / 360f);
        invalidate();
    }

    public void setOnColorChangedListener(OnColorChangedListener listener) {
        this.listener = listener;
    }

    /**
     * 颜色改变监听器
     */
    public interface OnColorChangedListener {
        /**
         * 颜色值改变时触发该事件
         *
         * @param color 颜色值
         */
        void onColorChanged(float color);
    }
}