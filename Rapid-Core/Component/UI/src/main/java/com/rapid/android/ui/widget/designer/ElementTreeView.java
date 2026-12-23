package com.rapid.android.ui.widget.designer;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.rapid.android.ui.R;
import com.rapid.api.component.designer.ElementTree;
import com.rapid.api.component.designer.element.Element;
import com.rapid.framework.data.variant.IntegerVariant;
import com.rapid.util.android.ContextUtils;
import com.qiplat.open.ui.util.DensityUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ElementTreeView extends LinearLayoutCompat implements ElementTree {
    private final static int DEFAULT_ACTIVE_COLOR = 0x30FF4000;
    private final static int DEFAULT_LINE_COLOR = 0XFF666666;
    private static int unitLeftMargin;
    private static int textPadding;
    private Context context;
    private Paint paint;
    private int lineColor = DEFAULT_LINE_COLOR;
    private int activeColor = DEFAULT_ACTIVE_COLOR;
    private final List<TextView> elementViews = new ArrayList<>();
    private Element rootNode;
    private Element currentElement;
    private OnElementSelectListener listener;
    private List<ElementTreeObserver> observers = new ArrayList<>();

    public ElementTreeView(@NonNull Context context) {
        this(context, null);
    }

    public ElementTreeView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ElementTreeView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    @Override
    public void setElements(Element rootNode) {
        this.rootNode = rootNode;
        refreshViews(rootNode);
    }

    @Override
    public void activeElement(Element element) {
        for (TextView view : elementViews) {
            if (view.getTag() == element) {
                selectTextView(view);
            }
        }
    }

    @Override
    public void resignCurrentElement() {
        for (TextView view : elementViews) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                view.setForeground(null);
            }
        }
        notifyObserversElementResign(currentElement);
    }

    @Override
    public Element getCurrentElement() {
        return currentElement;
    }

    @Override
    public boolean isEmpty() {
        return rootNode == null;
    }

    @Override
    public void notifyElementChanged() {
        if (rootNode == null) {
            return;
        }
        refreshViews(rootNode);
        invalidate();
    }

    @Override
    public void setOnElementSelectListener(OnElementSelectListener listener) {
        this.listener = listener;
    }

    @Override
    public void registerObserver(ElementTreeObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void unregisterObserver(ElementTreeObserver observer) {
        observers.remove(observer);
    }

    public void setActiveElementColor(int color) {
        this.activeColor = color;
        invalidate();
    }

    public void setLineColor(int lineColor) {
        this.lineColor = lineColor;
        this.paint.setColor(lineColor);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (TextView view : elementViews) {
            drawHorizonLine(canvas, view);
            drawVerticalLine(canvas, view);
        }
    }

    private void initView(Context context) {
        this.context = context;

        setWillNotDraw(false);
        setOrientation(VERTICAL);
        unitLeftMargin = DensityUtils.dipToPx(context, 24);
        textPadding = DensityUtils.dipToPx(context, 4);
        int padding = DensityUtils.dipToPx(context, 1);
        setPadding(padding, padding, padding, padding);
        this.paint = new Paint();
        this.paint.setStrokeWidth(1);
        this.paint.setAntiAlias(true);
        this.paint.setColor(lineColor);
    }

    private void refreshViews(Element rootNode) {
        int nodeSize = rootNode.countNode();
        int viewSize = elementViews.size();
        if (nodeSize < viewSize) {
            // 如果节点数量小于文本框总数,从当前布局内移除多余的文本框
            removeViews(nodeSize, viewSize - nodeSize);
            int index = 0;
            Iterator<TextView> iterator = elementViews.iterator();
            while (iterator.hasNext()) {
                iterator.next();
                if (index >= nodeSize) {
                    iterator.remove();
                }
                index++;
            }
        }
        refreshAllTextViews(rootNode);
    }

    private void refreshAllTextViews(Element rootElement) {
        IntegerVariant index = new IntegerVariant();
        rootElement.accept(node -> {
            if (index.getValue() < elementViews.size()) {
                updateTextView(elementViews.get(index.getValue()), node);
            } else {
                addTextView(node);
            }
            index.increase();
        });
    }

    @SuppressLint("SetTextI18n")
    private void updateTextView(TextView textView, Element element) {
        LinearLayoutCompat.LayoutParams params = (LinearLayoutCompat.LayoutParams) textView.getLayoutParams();
        params.leftMargin = getMargin(element);
        //params.topMargin = rowTopMargin;
        textView.setLayoutParams(params);
        textView.setText(element.getDisplayInfo());
        textView.setOnClickListener(v -> {
            selectTextView(textView);
            if (listener != null) {
                listener.onSelect(element);
            }
        });
        // 绑定TextView和Element
        textView.setTag(element);
    }

    private void addTextView(Element element) {
        TextView textView = new AppCompatTextView(context);
        textView.setTextSize(14f);
        textView.setTextColor(ContextUtils.getColor(context, R.color.textColorPrimary));
        textView.setSingleLine(true);
        textView.setPadding(0, textPadding, 0, textPadding);
        addView(textView);
        elementViews.add(textView);
        updateTextView(textView, element);
    }

    private void selectTextView(TextView view) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            for (TextView textView : elementViews) {
                textView.setForeground(null);
            }
            view.setForeground(new ColorDrawable(activeColor));
        }
        Element oldElement = currentElement;
        this.currentElement = (Element) view.getTag();
        notifyObserversElementActive(currentElement);
        notifyObserversElementResign(oldElement);
    }

    private void notifyObserversElementActive(Element element) {
        if (observers == null) {
            return;
        }
        for (ElementTreeObserver observer : observers) {
            observer.onElementActive(element);
        }
    }

    private void notifyObserversElementResign(Element element) {
        if (observers == null) {
            return;
        }
        for (ElementTreeObserver observer : observers) {
            observer.onElementResign(element);
        }
    }

    private void drawHorizonLine(Canvas canvas, View view) {
        Element element = (Element) view.getTag();
        if (element.isRoot()) {
            return;
        }
        float x = view.getX();
        float y = view.getY();
        int height = view.getHeight();
        y = height / 2f + y;
        canvas.drawLine(x - unitLeftMargin, y, x, y, paint);
    }

    private void drawVerticalLine(Canvas canvas, View view) {
        Element element = (Element) view.getTag();
        int size = element.countToLastChild();
        if (size == 0) {
            return;
        }
        float x = view.getX();
        float y = view.getY();
        int height = view.getHeight();
        float startY = y + height - textPadding;
        float endY = startY + textPadding + size * (height) - (height / 2.0f);
        canvas.drawLine(x, startY, x, endY, paint);
    }

    private int getNodeDepth(Element node) {
        Element tmp = node;
        int depth = 0;
        while (tmp.getParent() != null) {
            depth++;
            tmp = tmp.getParent();
        }
        return depth;
    }

    private int getMargin(Element node) {
        return unitLeftMargin * getNodeDepth(node);
    }
}
