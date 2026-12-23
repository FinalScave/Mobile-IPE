package com.rapid.framework.action;

/**
 * 带两个参数的动作
 * @param <T1> 参数1类型
 * @param <T2> 参数2类型
 * @param <T3> 参数3类型
 */
public interface Action3<T1, T2, T3> extends Action {
    /**
     * 执行动作
     * @param arg1 参数1
     * @param arg2 参数2
     * @param arg3 参数3
     */
    void perform(T1 arg1, T2 arg2, T3 arg3);
}
