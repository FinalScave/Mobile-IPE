package cn.tiecode.api.android.style.graphics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class TieShapeDrawable extends Drawable {
    private final Paint paint;
    private final Context context;
    private final Shape shape;
    private final RectF rect;

    public TieShapeDrawable(Context context, Shape shape, RectF rectF) {
        this.context = context;
        this.shape = shape;
        this.rect = rectF;
        this.paint = new Paint();
        this.paint.setAntiAlias(true);
    }

    private int getDimen(String value) {
        return DimenUtils.getDimen(context, value);
    }

    private int getColor(String text) {
        if (text != null && text.startsWith("#")) {
            return Color.parseColor(text);
        }
        return 0XFF000000;
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        int topLeftRadius = 0;
        int topRightRadius = 0;
        int bottomLeftRadius = 0;
        int bottomRightRadius = 0;
        if (shape.corners != null) {
            if (shape.corners.radius == null) {
                topLeftRadius = getDimen(shape.corners.topLeftRadius);
                topRightRadius = getDimen(shape.corners.topRightRadius);
                bottomLeftRadius = getDimen(shape.corners.bottomLeftRadius);
                bottomRightRadius = getDimen(shape.corners.bottomRightRadius);
            } else {
                topLeftRadius = topRightRadius = bottomLeftRadius = bottomRightRadius = getDimen(shape.corners.radius);
            }
        }
        if (shape.stroke != null) {
            paint.setStrokeWidth(getDimen(shape.stroke.width));
            paint.setColor(getColor(shape.stroke.color));
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawRoundRect(rect, topLeftRadius, bottomRightRadius, paint);
        }
        if (shape.solid != null) {
            paint.setColor(getColor(shape.solid.color));
            paint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(rect, topLeftRadius, bottomRightRadius, paint);
        }
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.OPAQUE;
    }
}
