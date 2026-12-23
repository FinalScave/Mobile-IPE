package com.rapid.api.framework.common.interaction;

import com.rapid.framework.data.descriptor.HighlightText;

public abstract class BaseSearchableItem implements SearchableItem {
    protected HighlightText title;
    protected HighlightText description;

    public void setTitle(HighlightText title) {
        this.title = title;
    }

    public void setDescription(HighlightText description) {
        this.description = description;
    }

    @Override
    public HighlightText getTitle() {
        return title;
    }

    @Override
    public HighlightText getDescription() {
        return description;
    }
}
