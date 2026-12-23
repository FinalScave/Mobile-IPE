package com.rapid.android.ui.widget.designer.left;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListView;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.rapid.android.ui.R;
import com.rapid.android.ui.widget.designer.ElementOperationBar;
import com.rapid.android.ui.widget.designer.ElementTreeView;
import com.rapid.android.ui.widget.designer.NestedExpandableListView;
import com.rapid.api.component.designer.ElementTree;
import com.rapid.api.component.designer.OperationBar;
import com.rapid.api.component.designer.element.ElementClass;
import com.rapid.api.component.designer.element.ElementClassGroup;

import java.util.List;

public class DesignerLeftView extends FrameLayout {
    private NestedExpandableListView itemListView;
    private ElementItemAdapter adapter;
    private ElementTreeView treeView;
    private ElementOperationBar operationBar;
    private ViewGroup customArea;
    private OnItemSelectListener listener;

    public DesignerLeftView(@NonNull Context context) {
        this(context, null);
    }

    public DesignerLeftView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public DesignerLeftView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public ElementTree getElementTree() {
        return treeView;
    }

    public OperationBar getOperationBar() {
        return operationBar;
    }

    public void addCustomView(View view) {
        customArea.addView(view);
    }

    public void loadElementItemGroups(List<ElementClassGroup> groups) {
        adapter.setElementItemGroups(groups);
    }

    public void setOnItemSelectListener(OnItemSelectListener listener) {
        this.listener = listener;
    }

    private void initView(Context context) {
        inflate(context, R.layout.local_layout_designer_left, this);
        this.itemListView = findViewById(R.id.layout_designer_left_list);
        this.treeView = findViewById(R.id.layout_designer_left_element_tree);
        this.operationBar = findViewById(R.id.layout_designer_left_operation_bar);
        this.customArea = findViewById(R.id.layout_designer_left_tool_root);

        this.adapter = new ElementItemAdapter(context);
        itemListView.setAdapter(adapter);
        itemListView.setOnChildClickListener(new ExpandableListView.OnChildClickListener() {
            @Override
            public boolean onChildClick(ExpandableListView parent, View v, int groupPosition, int childPosition, long id) {
                ElementClass item = adapter.getChild(groupPosition, childPosition);
                if (listener != null) {
                    listener.onSelect(item);
                }
                return true;
            }
        });
    }

    public interface OnItemSelectListener {
        void onSelect(ElementClass item);
    }
}
