package cn.tiecode.api.android.style.graphics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

/**
 * 结绳XML矢量图实现类
 * @author Scave
 */
public class TieVectorDrawable extends Drawable {
    private final List<PathData> data;
    private final Paint paint;
    private final Context context;
    private final RectF rect;

    public TieVectorDrawable(Context context, List<PathData> data, RectF rect) {
        this.context = context;
        this.data = data;
        this.rect = rect;
        this.paint = new Paint();
        this.paint.setAntiAlias(true);
    }

    private int getColor(String text) {
        if (text != null && text.startsWith("#")) {
            return Color.parseColor(text);
        }
        return 0XFF000000;
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        for (PathData pathData : data) {
            paint.setColor(getColor(pathData.fillColor));
            paint.setStrokeWidth(DimenUtils.getDimen(context, pathData.strokeWidth));
            pathData.path.addRect(rect, Path.Direction.CW);
            canvas.drawPath(pathData.path, paint);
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
