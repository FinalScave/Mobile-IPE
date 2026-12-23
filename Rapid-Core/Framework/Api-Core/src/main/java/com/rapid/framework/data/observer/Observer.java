package com.rapid.framework.data.observer;

/**
 * 数据观察者接口
 * @param <T>
 */
public interface Observer<T> {
    /**
     * 被观察对象数据变动
     * @param value 目标观察对象
     */
    void onUpdate(T value);
}
