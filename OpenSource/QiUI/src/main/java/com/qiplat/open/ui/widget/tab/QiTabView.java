package com.qiplat.open.ui.widget.tab;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.qiplat.open.ui.R;
import com.qiplat.open.ui.module.QiView;
import com.qiplat.open.ui.module.image.QiImageView;
import com.qiplat.open.ui.module.layout.QiLinearLayout;
import com.qiplat.open.ui.module.text.QiTextView;
import com.qiplat.open.ui.util.ViewUtils;

import org.jetbrains.annotations.NotNull;

/**
 * TabView
 * TabLayout子布局视图
 */
public class QiTabView extends FrameLayout {

    private final Context context;
    protected QiTextView titleView;
    protected QiImageView closeView;
    protected QiView indicatorView;
    protected QiLinearLayout rootView;
    private int tabIndex;

    public QiTabView(@NonNull @NotNull Context context) {
        super(context);
        this.context = context;
        init();
    }

    public QiTabView(@NonNull @NotNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        this.context = context;
        init();
    }

    public QiTabView(@NonNull @NotNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.context = context;
    }

    private void init() {
        LayoutInflater.from(context).inflate(R.layout.widget_tab_view, this, true);
        titleView = findViewById(R.id.tab_view_title);
        closeView = findViewById(R.id.tab_view_close);
        indicatorView = findViewById(R.id.tab_view_indicator);
        rootView = findViewById(R.id.tab_view_root);
    }

    public void setClosingEnabled(boolean enabled) {
        closeView.setVisibility(enabled ? VISIBLE : GONE);
    }

    /**
     * 设置TabView 的标题
     * @param title 标题
     */
    public void setTitle(String title) {
        titleView.setText(title);
    }

    /**
     * 获取TabView标题
     * @return 返回TabView标题
     */
    public String getTitle() {
        return titleView.getText().toString();
    }

    /**
     * 设置TabView是否被选中
     * @param selected 是否选中
     */
    public void setSelectState(boolean selected) {
        if (selected) {
            indicatorView.setVisibility(VISIBLE);
            rootView.setBackgroundColor(ViewUtils.getAttributeColor(context, R.attr.TabActiveColor));
        } else {
            indicatorView.setVisibility(GONE);
            rootView.setBackgroundColor(0);
        }
    }

    public boolean getSelectState() {
        return indicatorView.getVisibility() == VISIBLE;
    }

    /**
     * 获取Tab索引
     * @return 返回Tab索引
     */
    public final int getTabIndex() {
        return tabIndex;
    }

    public final void setTabIndex(int tabIndex) {
        this.tabIndex = tabIndex;
    }

    /**
     * 设置关闭按钮单击事件
     * @param listener 单击事件监听器
     */
    public void setCloseClickListener(OnClickListener listener) {
        closeView.setOnClickListener(listener);
    }

}
