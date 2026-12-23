package com.rapid.api.component.widget.window;

/**
 * 可进行替换操作的视图接口
 * @author Scave
 */
public interface Replaceable extends Searchable {
    /**
     * 是否能够替换
     */
    boolean canReplace();

    /**
     * 替换当前搜索选中项
     * @param replacement 欲替换成的内容
     */
    void replaceThis(String replacement);

    /**
     * 替换所有搜索到的内容
     * @param replacement 欲替换成的内容
     */
    void replaceAll(String replacement);

    /**
     * 替换所有搜索到的内容，并执行指定操作
     * @param replacement 欲替换成的内容
     * @param whenFinished 替换完成时的操作
     */
    void replaceAll(String replacement, final Runnable whenFinished);
}
