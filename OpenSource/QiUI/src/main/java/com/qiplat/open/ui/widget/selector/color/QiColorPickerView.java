package com.qiplat.open.ui.widget.selector.color;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.util.AttributeSet;
import android.view.View;
import android.graphics.PorterDuffXfermode;
import android.graphics.Shader;
import android.view.MotionEvent;

/**
 * 颜色空间选择视图
 */
public class QiColorPickerView extends View {
    private final Paint showPaint;
    private final Paint selectorPaint;
    private Shader shader1, shader2;
    private float touchX, touchY;
    private OnSVChangedListener listener;

    public QiColorPickerView(Context context) {
        this(context, null);
    }

    public QiColorPickerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        showPaint = new Paint();
        showPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.MULTIPLY));
        selectorPaint = new Paint();
        selectorPaint.setStrokeWidth(QiColorPickerLayout.size);
        selectorPaint.setStyle(Paint.Style.STROKE);
        selectorPaint.setAntiAlias(true);
        touchX = 0;
        touchY = 0;
        setBackgroundColor(Color.WHITE);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float margin = QiColorPickerLayout.margin;
        if (touchX == 0) {
            touchX = margin;
            touchY = margin;
        }
        float width = getWidth() - margin;
        float height = getHeight() - margin;
        showPaint.setShader(shader1);
        canvas.drawRect(margin, margin, width, height, showPaint);
        showPaint.setShader(shader2);
        canvas.drawRect(margin, margin, width, height, showPaint);
        canvas.drawCircle(touchX, touchY, QiColorPickerLayout.size, selectorPaint);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        float margin = QiColorPickerLayout.margin;
        shader1 = new LinearGradient(margin, margin, margin, h - margin, 0xffffffff, 0xff000000, LinearGradient.TileMode.CLAMP);
        shader2 = new LinearGradient(margin, margin, w - margin, margin, 0xffffffff, 0xff000000, LinearGradient.TileMode.CLAMP);
        super.onSizeChanged(w, h, oldw, oldh);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        touchX = event.getX();
        touchY = event.getY();
        float margin = QiColorPickerLayout.margin;
        float width = getWidth() - margin;
        if (touchX < margin) {
            touchX = margin;
        }
        if (touchX > width) {
            touchX = width;
        }
        float saturation = (touchX - margin) / (width - margin);
        float height = getHeight() - margin;
        if (touchY < margin) {
            touchY = margin;
        }
        if (touchY > height) {
            touchY = height;
        }
        float value = (touchY - margin) / (height - margin);
        int rgb = Color.HSVToColor(new float[]{height, 0.5f, value});
        selectorPaint.setColor(rgb);
        value = 1f - value;
        if (listener != null) {
            listener.onSVChanged(saturation, value);
        }
        invalidate();
        return true;
    }

    /**
     * 设置饱和度&亮度
     * @param saturation 饱和度
     * @param value 亮度
     */
    public void setSV(float saturation, float value) {
        float margin = QiColorPickerLayout.margin;
        float width = getWidth() - margin * 2;
        float height = getHeight() - margin * 2;
        value = 1f - value;
        touchX = margin + width * saturation;
        touchY = margin + height * value;
        int rgb = Color.HSVToColor(new float[]{height, 0.5f, value});
        selectorPaint.setColor(rgb);
        invalidate();
    }

    /**
     * 设置颜色
     * @param hue 色调
     */
    public void setColor(float hue) {
        float margin = QiColorPickerLayout.margin;
        int rgb = Color.HSVToColor(new float[]{hue, 1f, 1f});
        float width = getWidth() - margin;
        shader2 = new LinearGradient(margin, margin, width, margin, 0xffffffff, rgb, LinearGradient.TileMode.CLAMP);
        invalidate();
    }

    /**
     * 设置颜色空间变化监听器
     * @param listener OnSVChangedListener实例
     */
    public void setOnSVChangedListener(OnSVChangedListener listener) {
        this.listener = listener;
    }

    /**
     * 颜色空间改变监听器
     */
    public interface OnSVChangedListener {
        /**
         * 颜色空间改变时触发该事件
         *
         * @param saturation 饱和度
         * @param value      亮度
         */
        void onSVChanged(float saturation, float value);
    }

}
