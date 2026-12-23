package com.rapid.framework.action;

/**
 * 带两个参数的动作
 * @param <T1> 参数1类型
 * @param <T2> 参数2类型
 */
public interface Action2<T1, T2> extends Action {
    /**
     * 执行动作
     * @param arg1 参数1
     * @param arg2 参数2
     */
    void perform(T1 arg1, T2 arg2);
}
