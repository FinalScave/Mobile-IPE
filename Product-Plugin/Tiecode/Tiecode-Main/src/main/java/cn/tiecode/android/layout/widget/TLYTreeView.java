package cn.tiecode.android.layout.widget;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.rapid.util.android.ContextUtils;
import com.qiplat.open.ui.util.DensityUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import cn.tiecode.R;
import cn.tiecode.compiler.ide.tly.TLYEntity;
import cn.tiecode.compiler.ide.tly.TLYNode;
import cn.tiecode.compiler.ide.tly.TLYOperator;

/**
 * 布局树形图
 *
 * @author Scave
 */
public final class TLYTreeView extends LinearLayoutCompat {
    private final static int COLOR_SELECTED = 0x30FF4000;
    private static int LEFT_MARGIN;
    private static int TOP_MARGIN;
    private static int PADDING;

    private final Context context;
    private Paint paint;
    private int lineColor;
    private final List<TextView> views = new ArrayList<>();
    private TLYLayoutDesigner.ViewNode rootNode;

    public TLYTreeView(@NonNull Context context) {
        super(context);
        this.context = context;
        initView();
    }

    public TLYTreeView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        this.context = context;
        initView();
    }

    public TLYTreeView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.context = context;
        initView();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (TextView view : views) {
            drawHorizonLine(canvas, view);
            drawVerticalLine(canvas, view);
        }
    }

    private void initView() {
        setWillNotDraw(false);
        setOrientation(VERTICAL);
        LEFT_MARGIN = DensityUtils.dipToPx(context, 24);
        TOP_MARGIN = DensityUtils.dipToPx(context, 6);
        PADDING = DensityUtils.dipToPx(context, 1);
        setPadding(PADDING, PADDING, PADDING, PADDING);
        this.paint = new Paint();
        this.paint.setStrokeWidth(1);
        this.paint.setAntiAlias(true);
        this.paint.setColor(lineColor);
    }

    public void setLineColor(int lineColor) {
        this.lineColor = lineColor;
        this.paint.setColor(lineColor);
    }

    public void setData(TLYLayoutDesigner.ViewNode rootNode) {
        this.rootNode = rootNode;
        refreshViews(rootNode);
    }

    public void update() {
        if (rootNode == null) {
            return;
        }
        refreshViews(rootNode);
        invalidate();
    }

    public void selectViewNode(TLYLayoutDesigner.ViewNode viewNode) {
        for (TextView view : views) {
            if (view.getTag() == viewNode) {
                selectTextView(view);
            }
        }
    }

    public void unselectAll() {
        for (TextView view : views) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                view.setForeground(null);
            }
        }
    }

    /**
     * 增量更新结构文本视图
     *
     * @param node 视图根节点
     */
    private void refreshViews(TLYLayoutDesigner.ViewNode node) {
        List<TLYLayoutDesigner.ViewNode> viewNodes = flattenViewNode(node);
        int size = viewNodes.size();
        int viewSize = views.size();
        //如果节点数量等于文本框总数
        if (size == viewSize) {
            //逐一更改文本框内容
            for (int i = 0; i < size; i++) {
                TLYLayoutDesigner.ViewNode viewNode = viewNodes.get(i);
                changeTextView(i, viewNode);
            }
        } else if (size < viewSize) {
            //如果节点数量小于文本框总数
            //从当前布局内移除多余的文本框
            removeViews(size, viewSize - size);
            int index = 0;
            Iterator<TextView> iterator = views.iterator();
            while (iterator.hasNext()) {
                iterator.next();
                if (index >= size) {
                    iterator.remove();
                }
                index++;
            }
            //逐一更改文本框内容
            for (int i = 0; i < size; i++) {
                TLYLayoutDesigner.ViewNode viewNode = viewNodes.get(i);
                changeTextView(i, viewNode);
            }
        } else {
            //否则节点数量大于文本框总数
            //先把前面的文本框内容变更
            for (int i = 0; i < viewSize; i++) {
                TLYLayoutDesigner.ViewNode viewNode = viewNodes.get(i);
                changeTextView(i, viewNode);
            }
            //再新建新的文本框假如布局
            for (int i = viewSize; i < size; i++) {
                TLYLayoutDesigner.ViewNode viewNode = viewNodes.get(i);
                addTextView(viewNode);
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private void changeTextView(int i, TLYLayoutDesigner.ViewNode node) {
        TextView textView = views.get(i);
        LayoutParams params = (LayoutParams) textView.getLayoutParams();
        params.leftMargin = getMargin(node.entity);
        params.topMargin = TOP_MARGIN;
        textView.setLayoutParams(params);
        textView.setTag(node);
        String entityName = TLYOperator.getEntityName(node.entity);
        String entityClass = TLYOperator.getEntitySimpleClass(node.entity);
        textView.setText(entityClass + " (" + entityName + ")");
        textView.setOnClickListener(v -> {
            selectTextView(textView);
            node.select();
        });
    }

    private void addTextView(TLYLayoutDesigner.ViewNode node) {
        TextView textView = new AppCompatTextView(context);
        String entityName = TLYOperator.getEntityName(node.entity);
        String entityClass = TLYOperator.getEntitySimpleClass(node.entity);
        String text = entityClass + " (" + entityName + ")";
        textView.setText(text);
        textView.setTextSize(14f);
        textView.setTextColor(ContextUtils.getColor(context, R.color.textColorPrimary));
        LayoutParams params = new LayoutParams(-2, -2);
        params.leftMargin = getMargin(node.entity);
        params.topMargin = TOP_MARGIN;
        textView.setTag(node);
        addView(textView, params);
        textView.setOnClickListener(v -> {
            selectTextView(textView);
            node.select();
        });
        textView.setSingleLine(true);
        views.add(textView);
    }

    /**
     * 将ViewNode扁平化得到线性表
     *
     * @param node ViewNode根节点
     */
    private List<TLYLayoutDesigner.ViewNode> flattenViewNode(TLYLayoutDesigner.ViewNode node) {
        List<TLYLayoutDesigner.ViewNode> result = new ArrayList<>();
        result.add(node);
        if (node.view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) node.view;
            int count = viewGroup.getChildCount();
            for (int i = 0; i < count; i++) {
                View child = viewGroup.getChildAt(i);
                Object tag = child.getTag();
                if (!(tag instanceof TLYLayoutDesigner.ViewNode)) {
                    continue;
                }
                TLYLayoutDesigner.ViewNode viewNode = (TLYLayoutDesigner.ViewNode) tag;
                result.addAll(flattenViewNode(viewNode));
            }
        }
        return result;
    }

    private void selectTextView(TextView view) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            for (TextView textView : views) {
                textView.setForeground(null);
            }
            view.setForeground(new ColorDrawable(COLOR_SELECTED));
        }
    }

    /**
     * 画横线
     *
     * @param canvas current canvas
     * @param view   当前跟随的View
     */
    private void drawHorizonLine(Canvas canvas, View view) {
        TLYLayoutDesigner.ViewNode node = (TLYLayoutDesigner.ViewNode) view.getTag();
        if (node.entity.isRoot()) {
            return;
        }
        float x = view.getX();
        float y = view.getY();
        int height = view.getHeight();
        y = height / 2 + y;
        canvas.drawLine(x - LEFT_MARGIN, y, x, y, paint);
    }

    /**
     * 画竖线
     *
     * @param canvas current canvas
     * @param view   当前跟随的View
     */
    private void drawVerticalLine(Canvas canvas, View view) {
        TLYLayoutDesigner.ViewNode node = (TLYLayoutDesigner.ViewNode) view.getTag();
        int size = getChildrenSize(node.entity);
        if (size == 0) {
            return;
        }
        float x = view.getX();
        float y = view.getY();
        int height = view.getHeight();
        float startY = y + height;
        float endY = startY + size * (height + TOP_MARGIN) - (height / 2.0f);
        canvas.drawLine(x, startY, x, endY, paint);
    }

    private int getChildrenSize(TLYEntity node) {
        return getChildrenSizeInternal(node, node);
    }

    private int getChildrenSizeInternal(TLYEntity node, TLYNode source) {
        int count = 0;
        if (node.children == null) {
            return count;
        }
        count += node.children.size();
        List<TLYEntity> children = node.children;
        for (int i = 0, size = children.size(); i < size; i++) {
            if (i == size - 1 && node == source) {
                return count;
            } else {
                TLYEntity child = children.get(i);
                count += getChildrenSizeInternal(child, source);
            }
        }
        return count;
    }

    private int getDeep(TLYEntity node) {
        TLYEntity tmp = node;
        int deep = 0;
        while (tmp.parent != null) {
            deep++;
            tmp = tmp.parent;
        }
        return deep;
    }

    private int getMargin(TLYEntity node) {
        return LEFT_MARGIN * getDeep(node);
    }
}
