package com.rapid.android.ui.widget.designer;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.drawerlayout.widget.DrawerLayout;

import com.rapid.android.ui.R;
import com.rapid.android.ui.widget.designer.left.DesignerLeftView;
import com.rapid.android.ui.widget.designer.right.DesignerRightView;
import com.rapid.api.component.designer.LayoutDesigner;
import com.rapid.api.component.designer.ElementTree;
import com.rapid.api.component.designer.OperationBar;
import com.rapid.api.component.designer.element.Element;
import com.rapid.api.component.designer.element.ElementClassGroup;
import com.rapid.api.component.designer.element.ElementProvider;
import com.rapid.api.component.designer.property.Editor;

import java.util.List;

public class LayoutDesignerView extends FrameLayout implements LayoutDesigner {
    private DrawerLayout drawerLayout;
    private DesignerLeftView leftView;
    private DesignerRightView rightView;
    private ViewGroup contentView;
    private View leftButton;
    private View rightButton;
    private ElementProvider elementProvider;
    private DesignPresentation presentation;

    public LayoutDesignerView(@NonNull Context context) {
        this(context, null);
    }

    public LayoutDesignerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public LayoutDesignerView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    @Override
    public void setElementProvider(ElementProvider elementProvider) {
        this.elementProvider = elementProvider;
        List<ElementClassGroup> groups = elementProvider.getElementClassGroups();
        leftView.loadElementItemGroups(groups);
    }

    @Override
    public void setPropertyEditor(Editor editor) {
        rightView.withEditor(editor);
    }

    @Override
    public void setContentView(View view) {
        contentView.removeAllViews();
        contentView.addView(view);
    }

    @Override
    public ElementTree getElementTree() {
        return leftView.getElementTree();
    }

    @Override
    public OperationBar getOperationBar() {
        return leftView.getOperationBar();
    }

    @Override
    public void addViewToLeft(View view) {
        leftView.addCustomView(view);
    }

    @Override
    public void setDesignPresentation(DesignPresentation presentation) {
        this.presentation = presentation;
    }

    private void initView(Context context) {
        inflate(context, R.layout.widget_layout_designer, this);
        this.drawerLayout = findViewById(R.id.layout_designer_drawer);
        this.leftView = findViewById(R.id.layout_designer_left);
        this.rightView = findViewById(R.id.layout_designer_right);
        this.contentView = findViewById(R.id.layout_designer_content);
        this.leftButton = findViewById(R.id.layout_designer_button_left);
        this.rightButton = findViewById(R.id.layout_designer_button_right);

        leftButton.setOnTouchListener(new ButtonMoveListener());
        rightButton.setOnTouchListener(new ButtonMoveListener());

        initDrawerEvent();

        leftView.setOnItemSelectListener(item -> {
            // 如果没有任何组件,则直接添加
            if (getElementTree().isEmpty()) {
                Element element = elementProvider.addElement(null, item);
                getElementTree().setElements(element);
            } else {
                // 如果已经添加过组件,判断当前是否有选中的组件
                Element currentElement = getElementTree().getCurrentElement();
                if (currentElement == null) {
                    if (presentation == null) {
                        Toast.makeText(
                                context,
                                R.string.text_layout_designer_missing_element,
                                Toast.LENGTH_SHORT
                        ).show();
                    } else {
                        presentation.showMissingActiveElement();
                    }
                    return;
                }
                Element element = elementProvider.addElement(currentElement, item);
                currentElement.addChild(element);
                getElementTree().notifyElementChanged();
            }
        });
        rightView.withElementTree(getElementTree());
    }

    private void initDrawerEvent() {
        leftButton.setOnClickListener(v -> {
            drawerLayout.openDrawer(Gravity.LEFT);
        });
        rightButton.setOnClickListener(v -> {
            drawerLayout.openDrawer(Gravity.RIGHT);
        });
        drawerLayout.addDrawerListener(new DrawerLayout.DrawerListener() {
            @Override
            public void onDrawerSlide(@NonNull View drawerView, float slideOffset) {

            }

            @Override
            public void onDrawerOpened(@NonNull View drawerView) {
                if (drawerLayout.isDrawerOpen(rightView)) {
                    rightView.onShow();
                }
            }

            @Override
            public void onDrawerClosed(@NonNull View drawerView) {
                if (!drawerLayout.isDrawerOpen(rightView)) {
                    rightView.onHide();
                }
            }

            @Override
            public void onDrawerStateChanged(int newState) {

            }
        });
    }

    private static class ButtonMoveListener implements View.OnTouchListener {
        int downY = 0;
        float markedY = 0;

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            int y = (int) event.getRawY();
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    downY = y;
                    markedY = v.getTranslationY();
                    break;
                case MotionEvent.ACTION_MOVE:
                    v.setTranslationY(y - downY + markedY);
                    break;
            }
            return false;
        }
    }
}
