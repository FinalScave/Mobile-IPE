package com.qiplat.open.ui.widget.selector.color;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

public class TestView extends View {
    private final Paint paint, textPaint;
    private String text;
    private final AlphaPatternDrawable alphaPatternDrawable;
    private int color = 0;

    public TestView(Context context) {
        this(context, null);
    }

    public TestView(Context context, AttributeSet attrs) {
        super(context, attrs);
        alphaPatternDrawable = new AlphaPatternDrawable(AlphaView.dpToPx(context, 4));
        paint = new Paint();
        textPaint = new Paint();
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setAntiAlias(true);
        text = "";
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        textPaint.setTextSize(h);
        alphaPatternDrawable.setBounds(0, 0, w / 2 - QiColorPickerLayout.margin, h);
        super.onSizeChanged(w, h, oldw, oldh);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        alphaPatternDrawable.draw(canvas);
        float m = QiColorPickerLayout.margin;
        float w = getWidth() / 2;
        float h = getHeight();
        canvas.drawRect(0, 0, w - m, h, paint);
        float text_x = w + w / 2;
        float text_y = h - h / 10;
        canvas.drawText(text, text_x, text_y, textPaint);
        float text_w = textPaint.measureText(text);
        float text_left = text_x - text_w / 2;
    }

    private void text(int c) {
        text = String.format("0X%08X", c);
    }

    public void setColor(int color) {
        text(color);
        int x = getWidth() / 4 - QiColorPickerLayout.margin / 2;
        LinearGradient s = new LinearGradient(x - 1, 0, x + 1, 0,
                this.color, color, LinearGradient.TileMode.CLAMP);
        paint.setShader(s);
        invalidate();
    }

    public void setInitColor(int color) {
        text(color);
        this.color = color;
        int x = getWidth() / 4 - QiColorPickerLayout.margin / 2;
        LinearGradient s = new LinearGradient(x - 1, 0, x + 1, 0,
                color, color, LinearGradient.TileMode.CLAMP);
        paint.setShader(s);
        invalidate();
    }
}
