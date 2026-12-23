package com.rapid.framework.action;

/**
 * 带两个参数的动作
 * @param <T1> 参数1类型
 * @param <T2> 参数2类型
 */
public interface UndoableAction2<T1, T2> extends UndoableAction, Action2<T1, T2> {

}
