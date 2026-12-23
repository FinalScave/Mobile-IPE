package com.rapid.framework.action;

import com.rapid.framework.data.Key;
import com.rapid.framework.service.Service;
import com.rapid.util.function.Predicate;

import java.util.Collection;

/**
 * 动作管理器
 * 用于管理全局动作
 *
 * @author Scave
 */
public interface ActionManager extends Service {
    /**
     * 注册一个动作
     * @param <T> 动作类型
     * @param key    键
     * @param action 动作
     */
    <T extends Action> void registerAction(Key<T> key, T action);

    /**
     * 移除动作
     *
     * @param <T> 动作类型
     * @param key 动作的键名
     */
    <T extends Action> void removeAction(Key<T> key);

    /**
     * 执行指定动作
     *
     * @param key 动作的键名
     * @param <T> 动作的数据类型
     */
    <T extends Action0> void performAction0(Key<T> key);

    /**
     * 执行指定动作
     *
     * @param key 动作的键名
     * @param arg 执行动作的参数
     * @param <T> 动作的数据类型
     * @param <A> 参数的数据类型
     */
    <T extends Action1<A>, A> void performAction1(Key<T> key, A arg);

    /**
     * 执行指定动作
     *
     * @param key 动作的键名
     * @param arg1 参数1
     * @param arg2 参数2
     * @param <T> 动作的数据类型
     * @param <A1> 参数1的数据类型
     * @param <A2> 参数2的数据类型
     */
    <T extends Action2<A1, A2>, A1, A2> void performAction2(Key<T> key, A1 arg1, A2 arg2);

    /**
     * 执行指定动作
     *
     * @param key 动作的键名
     * @param arg1 参数1
     * @param arg2 参数2
     * @param arg3 参数3
     * @param <T> 动作的数据类型
     * @param <A1> 参数1的数据类型
     * @param <A2> 参数2的数据类型
     * @param <A3> 参数3的数据类型
     */
    <T extends Action3<A1, A2, A3>, A1, A2, A3> void performAction3(
            Key<T> key, A1 arg1, A2 arg2, A3 arg3);

    /**
     * 执行指定动作
     *
     * @param key 动作的键名
     * @param arg1 参数1
     * @param arg2 参数2
     * @param arg3 参数3
     * @param arg4 参数4
     * @param <T> 动作的数据类型
     * @param <A1> 参数1的数据类型
     * @param <A2> 参数2的数据类型
     * @param <A3> 参数3的数据类型
     * @param <A4> 参数4的数据类型
     */
    <T extends Action4<A1, A2, A3, A4>, A1, A2, A3, A4> void performAction4(
            Key<T> key, A1 arg1, A2 arg2, A3 arg3, A4 arg4);

    /**
     * 执行指定动作
     *
     * @param key       动作的键名
     * @param performer 动作执行器
     */
    <T extends Action> void performAction(Key<T> key, ActionPerformer<T> performer);

    /**
     * 执行指定动作
     *
     * @param action    动作
     * @param target 动作对象
     */
    <T extends UndoableAction0> void performAction0(T action, Object target);

    /**
     * 执行指定动作
     *
     * @param action    动作
     * @param target 动作对象
     */
    <T extends UndoableAction1<A>, A> void performAction1(T action, Object target, A arg);

    /**
     * 执行指定动作
     *
     * @param action    动作
     * @param target 动作对象
     */
    <T extends UndoableAction2<A1, A2>, A1, A2> void performAction2(T action, Object target, A1 arg1, A2 arg2);

    /**
     * 执行指定动作
     *
     * @param action    动作
     * @param target 动作对象
     */
    <T extends UndoableAction3<A1, A2, A3>, A1, A2, A3> void performAction3(
            T action, Object target, A1 arg1, A2 arg2, A3 arg3);

    /**
     * 执行指定动作
     *
     * @param action    动作
     * @param target 动作对象
     */
    <T extends UndoableAction4<A1, A2, A3, A4>, A1, A2, A3, A4> void performAction4(
            T action, Object target, A1 arg1, A2 arg2, A3 arg3, A4 arg4);

    /**
     * 执行指定动作
     *
     * @param action       动作
     * @param target    动作对象
     * @param performer 动作执行器
     */
    <T extends UndoableAction> void performAction(T action, Object target, ActionPerformer<T> performer);

    /**
     * 撤销指定动作
     * @param target 动作对象
     */
    void undoAction(Object target);

    /**
     * 重做指定动作
     * @param target 动作对象
     */
    void redoAction(Object target);

    /**
     * 销毁指定对象的动作
     * @param target 动作对象
     */
    void removeUndoableActions(Object target);

    /**
     * 获取所有动作
     */
    Collection<Action> getActions();

    /**
     * 获取指定动作
     *
     * @param key 动作的键名
     */
    <T extends Action> T getAction(Key<T> key);

    /**
     * 移除满足条件的Action
     * @param predicate 条件
     */
    void removeActionIf(Predicate<Action> predicate);

    /**
     * 动作执行器接口
     *
     * @param <T> 动作类型
     */
    interface ActionPerformer<T extends Action> {
        /**
         * 执行指定动作
         *
         * @param action 动作
         */
        void perform(T action);
    }
}
