package com.rapid.api.framework.common.theme.style;

import android.widget.ImageView;
import android.widget.TextView;

/**
 * 列表项视图设置器
 */
public interface ItemViewSetter extends ViewSetter {
    /**
     * 设置主要文本视图
     */
   void setPrimaryTextView(TextView view);
   /**
     * 设置次要文本视图
     */
   void setSecondaryTextView(TextView view);
    /**
     * 设置小文本视图
     */
    void setSmallTextView(TextView view);

    /**
     * 设置主要图像视图
     */
    void setPrimaryIconView(ImageView view);
    /**
     * 设置次要图像视图
     */
    void setSecondaryIconView(ImageView view);
}
