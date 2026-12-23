package com.rapid.api.framework.common.interaction;

import android.content.Context;

import com.rapid.api.graphics.icon.Icon;
import com.rapid.framework.data.descriptor.HighlightText;

/**
 * 可被搜索的对象
 */
public interface SearchableItem {
    Icon getIcon();

    HighlightText getTitle();

    HighlightText getDescription();

    void performClick(Context context);
}
