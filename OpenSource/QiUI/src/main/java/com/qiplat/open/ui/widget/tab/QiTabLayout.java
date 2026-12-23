package com.qiplat.open.ui.widget.tab;

import android.content.Context;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.WindowManager;
import android.widget.HorizontalScrollView;

import androidx.appcompat.widget.LinearLayoutCompat;

import com.qiplat.open.ui.util.DensityUtils;
import com.qiplat.open.ui.widget.tab.QiTabView;

public class QiTabLayout extends HorizontalScrollView {

    private final Context context;
    private OnTabCloseListener tabCloseListener;
    private OnTabSelectedListener selectedListener;
    private OnTabLongPressListener longPressListener;
    private LinearLayoutCompat rootView;
    private int screenWidth;
    private int currSelectedIndex = -1;

    public QiTabLayout(Context context) {
        super(context);
        this.context = context;
        initView();
    }

    public QiTabLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.context = context;
        initView();
    }

    public QiTabLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.context = context;
        initView();
    }

    public QiTabLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.context = context;
        initView();
    }

    private void initView() {
        setScrollBarSize(0);
        this.rootView = new LinearLayoutCompat(context);
        this.rootView.setOrientation(LinearLayoutCompat.HORIZONTAL);
        addView(rootView, LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        DisplayMetrics outMetrics = new DisplayMetrics();
        WindowManager manager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        manager.getDefaultDisplay().getMetrics(outMetrics);
        screenWidth = outMetrics.widthPixels;
    }

    private void checkShouldScroll() {
        QiTabView view = getSelectedTab();
        int scrollX = getScrollX();
        int viewX = (int) view.getX();
        int width = view.getWidth();
        if (viewX + width >= (screenWidth + scrollX)) {
            scrollTo(viewX - screenWidth / 2, getScrollY());
        } else if (scrollX - screenWidth > viewX + width) {
            scrollTo(viewX + screenWidth / 2, getScrollY());
        }
    }

    /**
     * 添加一个Tab
     *
     * @param title 欲添加Tab的标题
     */
    public final void addTab(String title) {
        QiTabView view = new QiTabView(context);
        view.setTitle(title);
        view.setTabIndex(rootView.getChildCount());
        view.setCloseClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                removeTabAt(view.getTabIndex());
            }
        });
        view.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                selectTab(view.getTabIndex());
            }
        });
        view.setOnLongClickListener(new OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (longPressListener != null) {
                    QiTabView tabView = (QiTabView) v;
                    longPressListener.onTabLongPress(tabView, tabView.getTabIndex());
                }
                return true;
            }
        });
        rootView.addView(view, DensityUtils.dipToPx(context, 120), LayoutParams.MATCH_PARENT);
        selectTab(view.getTabIndex());
    }

    /**
     * 获取指定索引处TabView实例
     *
     * @param index 索引
     * @return TieTabView实例
     */
    public final QiTabView getTabAt(int index) {
        return (QiTabView) rootView.getChildAt(index);
    }

    public final QiTabView getSelectedTab() {
        return getTabAt(currSelectedIndex);
    }

    /**
     * 移除指定索引处Tab
     *
     * @param index 索引
     */
    public final void removeTabAt(int index) {
        rootView.removeViewAt(index);
        if (tabCloseListener != null) {
            tabCloseListener.onTabClose(index);
        }
        int maxSelectableIndex = rootView.getChildCount() - 1;
        for (int i = index; i <= maxSelectableIndex; i++) {
            QiTabView child = ((QiTabView) rootView.getChildAt(i));
            child.setTabIndex(i);
        }
        if (index == currSelectedIndex) {
            if (maxSelectableIndex == 0) {
                selectTab(0);
            } else if (maxSelectableIndex >= index) {
                selectTab(currSelectedIndex);
            } else if (maxSelectableIndex == index - 1) {
                selectTab(currSelectedIndex - 1);
            }
        } else if (index < currSelectedIndex) {
            currSelectedIndex--;
        }
    }

    /**
     * 移除所有Tab项
     */
    public final void removeAllTabs() {
        rootView.removeAllViews();
    }

    /**
     * 选中指定索引处Tab
     *
     * @param index 索引
     */
    public final void selectTab(int index) {
        if (index < 0) {
            return;
        }
        if (currSelectedIndex >= 0 && currSelectedIndex < rootView.getChildCount()) {
            ((QiTabView) rootView.getChildAt(currSelectedIndex)).setSelectState(false);
        }
        QiTabView tabView = (QiTabView) rootView.getChildAt(index);
        tabView.setSelectState(true);
        if (selectedListener != null) {
            selectedListener.onTabSelected(tabView, index);
        }
        currSelectedIndex = index;
        checkShouldScroll();
    }

    /**
     * 更新指定索引处标题
     *
     * @param index 索引
     * @param title 标题
     */
    public final void updateTitle(int index, String title) {
        getTabAt(index).setTitle(title);
    }

    /**
     * 设置Tab被关闭时监听器
     *
     * @param listener OnTabCloseListener实例
     */
    public void setOnTabCloseListener(OnTabCloseListener listener) {
        this.tabCloseListener = listener;
    }

    /**
     * 设置Tab被选中时监听器
     *
     * @param listener OnTabSelectedListener实例
     */
    public void setOnTabSelectedListener(OnTabSelectedListener listener) {
        this.selectedListener = listener;
    }

    /**
     * 设置Tab被长按时监听器
     *
     * @param listener OnTabLongPressListener实例
     */
    public void setOnTabLongPressListener(OnTabLongPressListener listener) {
        this.longPressListener = listener;
    }

    /**
     * Tab关闭时监听器
     */
    public interface OnTabCloseListener {
        void onTabClose(int index);
    }

    /**
     * Tab选中时监听器
     */
    public interface OnTabSelectedListener {
        void onTabSelected(QiTabView tabView, int index);
    }

    /**
     * Tab长按时监听器
     */
    public interface OnTabLongPressListener {
        void onTabLongPress(QiTabView tabView, int index);
    }
}
