package com.rapid.framework.action;

/**
 * 带两个参数的动作
 * @param <T1> 参数1类型
 * @param <T2> 参数2类型
 * @param <T3> 参数3类型
 */
public interface UndoableAction3<T1, T2, T3> extends UndoableAction, Action3<T1, T2, T3> {

}
