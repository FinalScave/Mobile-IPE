package com.rapid.api.component.page;

/**
 * 具有动画并且带有返回操作的Activity
 * @author Scave
 */
public interface AnimBackActionablePage extends AnimActionablePage {
    /**
     * 设置返回上个界面的标题
     * @param title 返回控件的文字
     */
    void mSetBackText(String title);
}
