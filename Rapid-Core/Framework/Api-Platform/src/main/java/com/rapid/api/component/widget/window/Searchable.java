package com.rapid.api.component.widget.window;

/**
 * 可进行搜索的视图接口
 * @author Scave
 */
public interface Searchable {
    /**
     * 是否可以搜索
     */
    boolean canSearch();

    /**
     * 搜索指定内容
     * @param text 欲搜索内容
     */
    void search(String text);

    /**
     * 搜索指定内容
     * @param text 欲搜索内容
     * @param ignoreCase 是否忽略大小写
     * @param useRegex 是否使用正则表达式
     */
    void search(String text, boolean ignoreCase, boolean useRegex);

    /**
     * 停止搜索
     */
    void stopSearch();

    /**
     * 跳到前一个
     */
    boolean gotoPrevious();

    /**
     * 跳到下一个
     */
    boolean gotoNext();
}
