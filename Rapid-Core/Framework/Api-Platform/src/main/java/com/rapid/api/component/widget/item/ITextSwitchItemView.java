package com.rapid.api.component.widget.item;

public interface ITextSwitchItemView {
    String getKey();
    void setKey(String key);
    String getTitle();
    void setTitle(String title);
    String getDescription();
    void setDescription(String description);
    boolean isButtonChecked();
    void setButtonChecked(boolean checked);
    void setButtonListener(OnCheckedChangeListener listener);

    interface OnCheckedChangeListener {
        void onChange(ITextSwitchItemView view, boolean isChecked);
    }
}