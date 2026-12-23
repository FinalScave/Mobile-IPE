package com.rapid.framework.action;

/**
 * 带一个参数的动作
 * @param <T> 参数1类型
 */
public interface Action1<T> extends Action {
    /**
     * 执行动作
     * @param arg 参数1
     */
    void perform(T arg);
}
