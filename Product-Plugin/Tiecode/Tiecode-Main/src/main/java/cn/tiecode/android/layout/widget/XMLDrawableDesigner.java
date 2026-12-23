package cn.tiecode.android.layout.widget;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.LinearLayoutCompat;

import cn.tiecode.api.android.style.graphics.StyleNode;

/**
 * XML背景样式设计器
 * @author Scave
 */
public class XMLDrawableDesigner extends LinearLayoutCompat {

    private Context context;
    private StyleNode node;

    public XMLDrawableDesigner(@NonNull Context context) {
        super(context);
        this.context = context;
        initView();
    }

    public XMLDrawableDesigner(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        this.context = context;
        initView();
    }

    public XMLDrawableDesigner(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.context = context;
        initView();
    }

    private void initView() {

    }
}
