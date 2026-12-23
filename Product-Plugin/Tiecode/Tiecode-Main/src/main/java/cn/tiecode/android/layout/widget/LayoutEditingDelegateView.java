package cn.tiecode.android.layout.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.qiplat.open.ui.util.DensityUtils;
import com.qiplat.open.ui.util.ViewUtils;
import com.rapid.util.android.BitmapUtils;

import cn.tiecode.R;
import cn.tiecode.android.layout.util.ScreenUtils;

public class LayoutEditingDelegateView extends View implements View.OnTouchListener {
    // 当前选中控件的前景色
    private final static int COLOR_SELECTED = 0x30FF4000;
    // 辅助线颜色
    private final static int COLOR_LINE = 0XFFFF4000;
    // 辅助线逼近距离
    public final static float GUIDE_ALIGN_LENGTH = 15;
    private Paint paint;
    private View editingView;
    private int scaleButtonRadius;
    private boolean movable = true;
    private boolean guideEnabled = true;
    private boolean isMoved = false;
    private PointF downPoint = new PointF();
    private PointF viewPoint = new PointF();
    private PointF guidePoint = new PointF(-1, -1);
    private RectF foregroundRect = new RectF();
    private RectF scaleButtonRect = new RectF();
    private Bitmap bmpScale = BitmapUtils.getResBitmap(getContext(), R.drawable.ic_tiecode_designer_scale);
    private EditingPresentation presentation;

    public LayoutEditingDelegateView(Context context) {
        super(context);
        initView();
        this.scaleButtonRadius = DensityUtils.dipToPx(context, 12);
        setOnTouchListener(this);
    }

    public void setMovable(boolean movable) {
        this.movable = movable;
    }

    public void setGuideEnabled(boolean guideEnabled) {
        this.guideEnabled = guideEnabled;
    }

    public void setEditingView(View editingView) {
        this.editingView = editingView;
        updateForeground();
        updateScaleButton();
        invalidate();
    }

    public void setEditingPresentation(EditingPresentation presentation) {
        this.presentation = presentation;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        drawViewForeground(canvas);
        drawViewScaleButton(canvas);
        drawGuideLine(canvas);
    }

    private boolean isDownScale;
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        if (!movable || editingView == null) {
            return false;
        }
        float eventX = event.getX();
        float eventY = event.getY();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                downPoint.set(eventX, eventY);
                isDownScale = scaleButtonRect.contains(downPoint.x, downPoint.y);
                if (isDownScale) {
                    return true;
                }
                break;
            case MotionEvent.ACTION_MOVE:
                if (isDownScale) {
                    float deltaX = eventX - downPoint.x;
                    float deltaY = eventY - downPoint.y;
                    if (presentation != null) {
                        presentation.onViewScale(editingView, deltaX, deltaY);
                    }
                    downPoint.set(eventX, eventY);
                    return true;
                }
                break;
            case MotionEvent.ACTION_UP:
                if (isDownScale) {
                    if (presentation != null) {
                        presentation.onViewScaleEnd(editingView);
                    }
                }
                isDownScale = false;
                break;
        }
        return false;
    }

    private void initView() {
        this.paint = new Paint();
        paint.setStrokeWidth(1);
        paint.setAntiAlias(true);
        paint.setColor(COLOR_LINE);
    }

    private void drawViewForeground(Canvas canvas) {
        if (editingView == null) {
            return;
        }
        int originColor = paint.getColor();
        paint.setColor(COLOR_SELECTED);
        canvas.drawRect(foregroundRect, paint);
        paint.setColor(originColor);
    }

    private void drawViewScaleButton(Canvas canvas) {
        if (!movable || editingView == null || bmpScale == null) {
            return;
        }
        canvas.drawBitmap(bmpScale, null, scaleButtonRect, paint);
    }

    private void drawGuideLine(Canvas canvas) {
        if (Float.compare(guidePoint.x, -1) != 0) {
            canvas.drawLine(guidePoint.x, 0, guidePoint.x, ScreenUtils.getScreenHeight(getContext()), paint);
        }
        if (Float.compare(guidePoint.y, -1) != 0) {
            canvas.drawLine(0, guidePoint.y, ScreenUtils.getScreenWidth(getContext()), guidePoint.y, paint);
        }
    }

    public PointF updateGuideLine() {
        float currX = editingView.getX();
        float currY = editingView.getY();
        float distanceX = Integer.MAX_VALUE;
        float distanceY = Integer.MAX_VALUE;
        ViewGroup parent = (ViewGroup) editingView.getParent();
        float guideX = -1, guideY = -1;
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child == editingView) {
                continue;
            }
            float childX = child.getX();
            float tmpX = Math.abs(childX - currX);
            if (tmpX < distanceX) {
                distanceX = tmpX;
                guideX = childX;
            }
            float childY = child.getY();
            float tmpY = Math.abs(childY- currY);
            if (tmpY < distanceY) {
                distanceY = tmpY;
                guideY = childY;
            }
        }
        guidePoint.set(guideX, guideY);
        return guidePoint;
    }

    public void cancelGuideLine() {
        guidePoint.set(-1, -1);
        invalidate();
    }

    public void updateForeground() {
        if (editingView == null) {
            return;
        }
        foregroundRect = ViewUtils.getViewRectInRoot(editingView, (View) getParent());
    }

    public void updateScaleButton() {
        if (editingView == null) {
            return;
        }
        RectF rect = ViewUtils.getViewRectInRoot(editingView, (View) getParent());
        scaleButtonRect.set(rect.right - scaleButtonRadius, rect.bottom - scaleButtonRadius,
                rect.right + scaleButtonRadius, rect.bottom + scaleButtonRadius);
    }

    public interface EditingPresentation {
        void onViewScale(View view, float deltaX, float deltaY);
        void onViewScaleEnd(View view);
    }
}
