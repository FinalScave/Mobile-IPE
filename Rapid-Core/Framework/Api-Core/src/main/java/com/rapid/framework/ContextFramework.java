package com.rapid.framework;

import com.rapid.framework.action.Action;
import com.rapid.framework.action.Action0;
import com.rapid.framework.action.Action1;
import com.rapid.framework.action.Action2;
import com.rapid.framework.action.Action3;
import com.rapid.framework.action.Action4;
import com.rapid.framework.action.ActionManager;
import com.rapid.framework.action.UndoableAction;
import com.rapid.framework.action.UndoableAction0;
import com.rapid.framework.action.UndoableAction1;
import com.rapid.framework.action.UndoableAction2;
import com.rapid.framework.action.UndoableAction3;
import com.rapid.framework.action.UndoableAction4;
import com.rapid.framework.data.DataHolder;
import com.rapid.framework.data.Key;
import com.rapid.framework.data.LazyData;
import com.rapid.framework.data.SharedPreferences;
import com.rapid.framework.data.SystemPath;
import com.rapid.framework.data.notification.NotificationManager;
import com.rapid.framework.service.ServiceManager;
import com.rapid.util.function.Predicate;

/**
 * 全局环境框架类。
 * 该接口在移动端只做单框架实现，避免内存负载过大，在PC端可做扁平化实现，拆解环境中数据和组件分类，分发到各单元框架中去
 */
public interface ContextFramework extends EventFramework, FrameworkManager, ServiceManager {
    //=========================================数据
    <T> void putData(Key<T> key, T data);

    <T> void putLazyData(Key<T> key, LazyData<T> data);

    <T> void putWeakData(Key<T> key, T data);

    <T> void removeData(Key<T> key);

    <T> T getData(Key<T> key);

    DataHolder getDataHolder();

    NotificationManager getNotificationManager();

    SharedPreferences getSharedPreferences();

    void setSystemPath(SystemPath path);

    SystemPath getSystemPath();

    //=========================================动作
    <T extends Action> void registerAction(Key<T> key, T action);

    <T extends Action> void removeAction(Key<T> key);

    <T extends Action0> void performAction0(Key<T> key);

    <T extends Action1<A>, A> void performAction1(Key<T> key, A arg);

    <T extends Action2<A1, A2>, A1, A2> void performAction2(Key<T> key, A1 arg1, A2 arg2);

    <T extends Action3<A1, A2, A3>, A1, A2, A3> void performAction3(
            Key<T> key, A1 arg1, A2 arg2, A3 arg3);

    <T extends Action4<A1, A2, A3, A4>, A1, A2, A3, A4> void performAction4(
            Key<T> key, A1 arg1, A2 arg2, A3 arg3, A4 arg4);

    <T extends Action> void performAction(Key<T> key, ActionManager.ActionPerformer<T> performer);

    <T extends UndoableAction0> void performAction0(T action, Object target);

    <T extends UndoableAction1<A>, A> void performAction1(T action, Object target, A arg);

    <T extends UndoableAction2<A1, A2>, A1, A2> void performAction2(T action, Object target, A1 arg1, A2 arg2);

    <T extends UndoableAction3<A1, A2, A3>, A1, A2, A3> void performAction3(
            T action, Object target, A1 arg1, A2 arg2, A3 arg3);

    <T extends UndoableAction4<A1, A2, A3, A4>, A1, A2, A3, A4> void performAction4(
            T action, Object target, A1 arg1, A2 arg2, A3 arg3, A4 arg4);

    <T extends UndoableAction> void performAction(T action, Object target, ActionManager.ActionPerformer<T> performer);

    void undoAction(Object target);

    void redoAction(Object target);

    void removeActionIf(Predicate<Action> predicate);
}
