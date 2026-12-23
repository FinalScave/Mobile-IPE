package com.rapid.api.ext.file;

/**
 * 对象打开方式的接口
 * @param <T> 对象类型
 */
public interface ObjectOpeningOption<T> {
    /**
     * 打开方式的名称
     */
    String getName();

    /**
     * 打开目标对象
     * @param target 目标对象
     */
    void open(T target);
}
