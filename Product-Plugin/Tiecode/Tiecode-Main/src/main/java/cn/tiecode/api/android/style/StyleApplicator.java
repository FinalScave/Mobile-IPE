package cn.tiecode.api.android.style;

import android.view.View;

import cn.tiecode.api.android.style.graphics.StyleNode;

/**
 * Style applicator
 * @author Scave
 */
public interface StyleApplicator {

    /**
     * 将style应用到指定View
     */
    void applyView(View view, StyleNode node);
}
