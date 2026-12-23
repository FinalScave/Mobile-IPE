package com.rapid.android.ui.widget.designer.right;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ExpandableListView;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.rapid.android.ui.R;
import com.rapid.android.ui.widget.designer.VisibilityObserver;
import com.rapid.api.component.designer.ElementTree;
import com.rapid.api.component.designer.element.Element;
import com.rapid.api.component.designer.element.ElementClass;
import com.rapid.api.component.designer.property.Editor;
import com.rapid.api.component.designer.property.Property;
import com.rapid.api.component.designer.property.PropertyGroup;
import com.rapid.api.component.designer.property.Value;

import java.util.List;

public class DesignerRightView extends FrameLayout
        implements ElementTree.ElementTreeObserver, VisibilityObserver {
    private TextView nameView;
    private ExpandableListView propertyListView;
    private PropertyItemAdapter adapter;
    private Element element;
    private Editor editor;

    public DesignerRightView(@NonNull Context context) {
        this(context, null);
    }

    public DesignerRightView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public DesignerRightView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    @Override
    public void onElementActive(Element element) {
        this.element = element;
    }

    @Override
    public void onElementResign(Element element) {
    }

    @Override
    public void onShow() {
        if (element != null) {
            ElementClass elementClass = element.getElementClass();
            List<PropertyGroup> propertyGroups = elementClass.getEditablePropertyGroups();
            adapter.setPropertyItemGroups(propertyGroups);
        }
    }

    @Override
    public void onHide() {

    }

    public void withElementTree(ElementTree elementTree) {
        elementTree.registerObserver(this);
    }

    public void withEditor(Editor editor) {
        this.editor = editor;
    }

    private void initView(Context context) {
        inflate(context, R.layout.local_layout_designer_right, this);
        this.nameView = findViewById(R.id.layout_designer_right_name);
        this.propertyListView = findViewById(R.id.layout_designer_right_list);

        this.adapter = new PropertyItemAdapter(context);
        propertyListView.setAdapter(adapter);
        propertyListView.setOnChildClickListener(new ExpandableListView.OnChildClickListener() {
            @Override
            public boolean onChildClick(ExpandableListView parent, View v, int groupPosition, int childPosition, long id) {
                if (editor != null) {
                    Property property = adapter.getChild(groupPosition, childPosition);
                    editor.editProperty(element, property, new EditorCallback());
                }
                return true;
            }
        });
    }

    private class EditorCallback implements Editor.Callback {
        @Override
        public void updateProperty(Property property, Value<?> value) {
            element.setProperty(property, value);
        }
    }
}
