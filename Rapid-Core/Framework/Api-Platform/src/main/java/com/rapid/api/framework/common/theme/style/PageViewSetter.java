package com.rapid.api.framework.common.theme.style;

import android.view.View;
import android.widget.TextView;

/**
 * 视图设置器
 */
public interface PageViewSetter extends ViewSetter {
    /**
     * 设置顶部栏
     */
    void setTopBar(View view);

    /**
     * 设置顶部栏标题
     */
    void setTopBarTitle(TextView view);

    /**
     * 设置底部栏
     */
    void setBottomBar(View view);

    /**
     * 设置返回标题
     */
    void setBackText(TextView view);
}
