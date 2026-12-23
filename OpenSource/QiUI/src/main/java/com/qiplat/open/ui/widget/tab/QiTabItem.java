package com.qiplat.open.ui.widget.tab;

import java.util.Objects;

/**
 * Tab项数据模型
 */
public final class QiTabItem {
    /**
     * Tab项的标题
     */
    public final String title;
    /**
     * 是否支持移除
     */
    public final boolean supportRemoving;
    /**
     * 是否自适应宽度
     */
    public final boolean autoAdjusting;

    public QiTabItem(String title) {
        this.title = title;
        this.supportRemoving = true;
        this.autoAdjusting = true;
    }

    public QiTabItem(String title, boolean supportRemoving, boolean autoAdjusting) {
        this.title = title;
        this.supportRemoving = supportRemoving;
        this.autoAdjusting = autoAdjusting;
    }

    public QiTabItem copyForNewTitle(String newTitle) {
        return new QiTabItem(newTitle, supportRemoving, autoAdjusting);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        QiTabItem qiTabItem = (QiTabItem) o;
        return supportRemoving == qiTabItem.supportRemoving && autoAdjusting == qiTabItem.autoAdjusting && Objects.equals(title, qiTabItem.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, supportRemoving, autoAdjusting);
    }
}
