package com.rapid.api.framework.common.theme.style;

import android.widget.ImageView;
import android.widget.TextView;

/**
 * 工具视图设置器
 */
public interface ToolViewSetter extends ViewSetter {

    /**
     * 设置图标
     */
    void setIconView(ImageView view);

    /**
     * 设置提示文本
     */
    void setTipTextView(TextView view);

}
