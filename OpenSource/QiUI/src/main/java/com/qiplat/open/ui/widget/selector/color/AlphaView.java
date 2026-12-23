package com.qiplat.open.ui.widget.selector.color;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

/**
 * 透明度拖动选择视图
 */
public class AlphaView extends View {
    private final AlphaPatternDrawable alphaPatternDrawable;
    private final Paint mPaint;
    private Shader shader;
    private float touchX;
    private OnAlphaChangedListener listener;

    public AlphaView(Context context) {
        this(context, null);
    }

    public AlphaView(Context context, AttributeSet attrs) {
        super(context, attrs);
        mPaint = new Paint();
        alphaPatternDrawable = new AlphaPatternDrawable(dpToPx(context, 4));
        touchX = 0;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        float margin = QiColorPickerLayout.margin;
        this.shader = new LinearGradient(margin, margin, w - margin, margin, 0xff000000, 0, Shader.TileMode.CLAMP);
        int mm = (int) margin;
        alphaPatternDrawable.setBounds(mm, mm, w - mm, h - mm);
        super.onSizeChanged(w, h, oldw, oldh);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float margin = QiColorPickerLayout.margin;
        if (touchX == 0) {
            touchX = margin;
        }
        float width = getWidth() - margin;
        float height = getHeight() - margin;
        alphaPatternDrawable.draw(canvas);
        mPaint.setShader(shader);
        canvas.drawRect(margin, margin, width, height, mPaint);
        canvas.drawRect(touchX - QiColorPickerLayout.size, margin, touchX + QiColorPickerLayout.size, height, QiColorPickerLayout.label);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        touchX = event.getX();
        float margin = QiColorPickerLayout.margin;
        float width = getWidth() - margin;
        if (touchX < margin) {
            touchX = margin;
        }
        if (touchX > width) {
            touchX = width;
        }
        float percentage = (touchX - margin) / (width - margin);
        if (listener != null) {
            listener.OnAlphaChanged((1 - percentage) * 255);
        }
        invalidate();
        return true;
    }

    /**
     * 设置颜色值色调
     *
     * @param hue 色调
     */
    public void setColor(float hue) {
        float[] hsv = {hue, 1f, 1f};
        int color = Color.HSVToColor(hsv);
        int alphaColor = Color.HSVToColor(0, hsv);
        float margin = QiColorPickerLayout.margin;
        this.shader = new LinearGradient(margin, margin, getWidth() - margin, margin, color, alphaColor, Shader.TileMode.MIRROR);
        invalidate();
    }

    /**
     * 设置颜色透明度
     *
     * @param alpha 透明度
     */
    public void setColorAlpha(float alpha) {
        float percentage = alpha / 255f;
        float margin = QiColorPickerLayout.margin;
        float width = getWidth() - margin * 2;
        touchX = margin + width * (1 - percentage);
        invalidate();
    }

    public static int dpToPx(Context context, float dpValue) {
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        float val = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dpValue, metrics);
        int res = (int) (val + 0.5); // Round
        // Ensure at least 1 pixel if val was > 0
        return res == 0 && val > 0 ? 1 : res;
    }

    public void setOnAlphaChangedListener(OnAlphaChangedListener listener) {
        this.listener = listener;
    }

    /**
     * 透明度改变监听器
     */
    public interface OnAlphaChangedListener {
        /**
         * 透明度改变时触发该事件
         *
         * @param alpha 透明度
         */
        void OnAlphaChanged(float alpha);
    }
}