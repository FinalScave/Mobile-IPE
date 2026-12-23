package cn.tiecode.android.layout.widget;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;

import java.util.List;

public class SpringArrowRenderer {
    private Paint paint;
    private Path path;
    private List<SpringModel> springModels;
    private int bufferLineLength = 30;
    private int coilWidth = 15;
    private int coilHeight = 30;
    private float arrowHeadLength = 20;
    private float arrowHeadAngle = 45;

    public SpringArrowRenderer() {
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0xFF000000);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(5);
        path = new Path();
    }

    public void setSpringModels(List<SpringModel> springModels) {
        this.springModels = springModels;
    }

    public void setBufferLineLength(int bufferLineLength) {
        this.bufferLineLength = bufferLineLength;
    }

    public void setCoilWidth(int coilWidth) {
        this.coilWidth = coilWidth;
    }

    public void setCoilHeight(int coilHeight) {
        this.coilHeight = coilHeight;
    }

    public void draw(Canvas canvas) {
        if (springModels == null || springModels.isEmpty()) {
            return;
        }
        for (SpringModel model : springModels) {
            if (model.isHorizontal()) {
                drawHorizontalSpring(canvas, model);
            } else {
                drawVerticalSpring(canvas, model);
            }
        }
    }

    private void drawHorizontalSpring(Canvas canvas, SpringModel model) {
        boolean reverse = (model.direction == SpringModel.DIRECTION_TO_LEFT);
        int reverseBase = reverse ? -1 : 1;
        float bufferWidth = bufferLineLength;
        float lineStartX = model.orthogonalPoint.x;
        float lineEndX = lineStartX + model.length * reverseBase;
        float springStartX = lineStartX + bufferWidth * reverseBase;
        float springEndX = lineEndX - bufferWidth * reverseBase;
        float y = model.orthogonalPoint.y;
        // 画一条直线缓冲起始点到弹簧的距离
        canvas.drawLine(lineStartX, y, springStartX, y, paint);
        // 绘制弹簧箭头主体
        path.moveTo(springStartX, y);
        float deltaStartX = coilWidth / 2f * reverseBase;
        float deltaEndX = coilWidth * reverseBase;
        float count = (Math.abs(springEndX - springStartX) / coilWidth) / 2;
        int intCount = (int) count;
        float redundant = (count - intCount) * coilWidth * 2;
        springEndX -= redundant;
        for (int i = 0; i < intCount; i++) {
            path.rQuadTo(deltaStartX, -coilHeight, deltaEndX, 0);
            path.rQuadTo(deltaStartX, coilHeight, deltaEndX, 0);
        }
        canvas.drawPath(path, paint);
        // 画一条直线缓冲弹簧到箭头的距离
        canvas.drawLine(springEndX, y, lineEndX, y, paint);
        // 绘制箭头
        drawHorizontalArrow(canvas, lineEndX, y, reverse);
    }

    private void drawVerticalSpring(Canvas canvas, SpringModel model) {
        boolean reverse = (model.direction == SpringModel.DIRECTION_TO_TOP);
        int reverseBase = reverse ? -1 : 1;
        float bufferWidth = bufferLineLength;
        float lineStartY = model.orthogonalPoint.y;
        float lineEndY = lineStartY + model.length * reverseBase;
        float springStartY = lineStartY + bufferWidth * reverseBase;
        float springEndY = lineEndY - bufferWidth * reverseBase;
        float x = model.orthogonalPoint.x;
        // 画一条直线缓冲起始点到弹簧的距离
        canvas.drawLine(x, lineStartY, x, springStartY, paint);
        // 绘制弹簧箭头主体
        path.moveTo(x, springStartY);
        float deltaStartY = coilWidth / 2f * reverseBase;
        float deltaEndY = coilWidth * reverseBase;
        float count = (Math.abs(springEndY - springStartY) / coilWidth) / 2;
        int intCount = (int) count;
        float redundant = (count - intCount) * coilWidth * 2;
        springEndY -= redundant;
        for (int i = 0; i < intCount; i++) {
            path.rQuadTo(-coilHeight, deltaStartY, 0, deltaEndY);
            path.rQuadTo(coilHeight, deltaStartY, 0, deltaEndY);
        }
        canvas.drawPath(path, paint);
        // 画一条直线缓冲弹簧到箭头的距离
        canvas.drawLine(x, springEndY, x, lineEndY, paint);
        // 绘制箭头
        drawVerticalArrow(canvas, x, lineEndY, reverse);
    }

    private void drawHorizontalArrow(Canvas canvas, float x, float y, boolean reverse) {
        double radians = Math.toRadians(arrowHeadAngle);
        int reverseBase = reverse ? -1 : 1;
        float x1 = (float) (x - reverseBase * arrowHeadLength * Math.cos(radians));
        float y1 = (float) (y - arrowHeadLength * Math.sin(radians));
        float x2 = (float) (x - reverseBase * arrowHeadLength * Math.sin(radians));
        float y2 = (float) (y + arrowHeadLength * Math.cos(radians));
        canvas.drawLine(x, y, x1, y1, paint);
        canvas.drawLine(x, y, x2, y2, paint);
    }

    private void drawVerticalArrow(Canvas canvas, float x, float y, boolean reverse) {
        double radians = Math.toRadians(arrowHeadAngle);
        int reverseBase = reverse ? -1 : 1;
        float x1 = (float) (x - arrowHeadLength * Math.sin(radians));
        float y1 = (float) (y - reverseBase * arrowHeadLength * Math.cos(radians));
        float x2 = (float) (x + arrowHeadLength * Math.cos(radians));
        float y2 = (float) (y - reverseBase * arrowHeadLength * Math.sin(radians));
        canvas.drawLine(x, y, x1, y1, paint);
        canvas.drawLine(x, y, x2, y2, paint);
    }

    public static class SpringModel {
        public final static int DIRECTION_TO_LEFT = 0;
        public final static int DIRECTION_TO_RIGHT = 1;
        public final static int DIRECTION_TO_TOP = 2;
        public final static int DIRECTION_TO_BOTTOM = 3;

        public int direction;
        public PointF orthogonalPoint;
        public float length;

        public boolean isHorizontal() {
            return direction == DIRECTION_TO_LEFT || direction == DIRECTION_TO_RIGHT;
        }

        public boolean isVertical() {
            return direction == DIRECTION_TO_TOP || direction == DIRECTION_TO_BOTTOM;
        }
    }
}
