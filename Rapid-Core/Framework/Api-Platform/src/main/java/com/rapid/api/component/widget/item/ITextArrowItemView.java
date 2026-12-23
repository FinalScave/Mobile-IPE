package com.rapid.api.component.widget.item;

import android.view.View;

public interface ITextArrowItemView {
    String getTitle();
    void setTitle(String title);
    String getDescription();
    void setDescription(String description);
    String getDefaultText();
    void setDefaultText(String text);
    void setClick(View.OnClickListener listener);
    void setItemEnabled(boolean enabled);
    void setLongClick(View.OnLongClickListener listener);
}