package com.rapid.api.component.widget.item;

import android.view.View;

public interface ISettingGroupView {
    String getTitle();
    void setTitle(String title);
    ITextSwitchItemView addSwitchItem(String title, String description, boolean state);
    ITextSwitchItemView addSwitchItem(String title, String description, boolean state, ITextSwitchItemView.OnCheckedChangeListener listener);
    ITextSwitchItemView addSwitchItem(String title, String description, String key, boolean state);
    ITextSwitchItemView addSwitchItem(String title, String description, String key, boolean state, ITextSwitchItemView.OnCheckedChangeListener listener);
    ITextSwitchItemView addSwitchItemToFront(String title, String description, boolean state);
    ITextSwitchItemView addSwitchItemToFront(String title, String description, boolean state, ITextSwitchItemView.OnCheckedChangeListener listener);
    ITextSwitchItemView addSwitchItemToFront(String title, String description, String key, boolean state);
    ITextSwitchItemView addSwitchItemToFront(String title, String description, String key, boolean state, ITextSwitchItemView.OnCheckedChangeListener listener);
    void addSwitchItem(ITextSwitchItemView switchItemView);
    ITextArrowItemView addArrowItem(String title, String description, View.OnClickListener listener);
    ITextArrowItemView addArrowItem(String title, String description, String defaultText, View.OnClickListener listener);
    ITextArrowItemView addArrowItemToFront(String title, String description, View.OnClickListener listener);
    ITextArrowItemView addArrowItemToFront(String title, String description, String defaultText, View.OnClickListener listener);
    void addArrowItem(ITextArrowItemView arrowItemView);
    void removeAllItem();
}