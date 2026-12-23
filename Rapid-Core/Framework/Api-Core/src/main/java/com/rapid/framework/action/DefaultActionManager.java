package com.rapid.framework.action;

import android.util.ArrayMap;

import com.rapid.framework.Asynchronous;
import com.rapid.framework.BackgroundTask;
import com.rapid.framework.data.Key;
import com.rapid.util.function.Consumer;
import com.rapid.util.function.Predicate;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Stack;

public class DefaultActionManager implements ActionManager {
    private Map<Key<? extends Action>, Action> actionMap = new ArrayMap<>();
    // 对原始Action做一个备份
    private Map<Key<? extends Action>, Action> actionBackups = new ArrayMap<>();
    //某个对象已经做出的动作集
    private Map<WeakReference<Object>, Stack<UndoableAction>> didActions = new ArrayMap<>();
    //某个对象撤销的动作集
    private Map<WeakReference<Object>, Stack<UndoableAction>> unDidActions = new ArrayMap<>();

    @Override
    public void dispose() {
        actionMap.clear();
        actionMap = null;
        actionBackups.clear();
        actionBackups = null;
        didActions.clear();
        didActions = null;
        unDidActions.clear();
        unDidActions = null;
    }

    @Override
    public synchronized <T extends Action> void registerAction(Key<T> key, T action) {
        Action existsAction = actionMap.get(key);
        // 如果已经注册过一次
        if (existsAction != null) {
            // 并且没有备份
            if (!actionBackups.containsKey(key)) {
                // 则备份一下
                actionBackups.put(key, existsAction);
            }
        }
        actionMap.put(key, action);
    }

    @Override
    public synchronized <T extends Action> void removeAction(Key<T> key) {
        actionMap.remove(key);
        actionBackups.remove(key);
    }

    @Override
    public <T extends Action0> void performAction0(Key<T> key) {
        T action = getAction(key);
        doSyncOrAsyncAction(action, Action0::perform);
    }

    @Override
    public <T extends Action1<A>, A> void performAction1(Key<T> key, A arg) {
        T action = getAction(key);
        doSyncOrAsyncAction(action, t -> t.perform(arg));
    }

    @Override
    public <T extends Action2<A1, A2>, A1, A2> void performAction2(Key<T> key, A1 arg1, A2 arg2) {
        T action = getAction(key);
        doSyncOrAsyncAction(action, t -> t.perform(arg1, arg2));
    }

    @Override
    public <T extends Action3<A1, A2, A3>, A1, A2, A3> void performAction3(Key<T> key, A1 arg1, A2 arg2, A3 arg3) {
        T action = getAction(key);
        doSyncOrAsyncAction(action, t -> t.perform(arg1, arg2, arg3));
    }

    @Override
    public <T extends Action4<A1, A2, A3, A4>, A1, A2, A3, A4> void performAction4(Key<T> key, A1 arg1, A2 arg2, A3 arg3, A4 arg4) {
        T action = getAction(key);
        doSyncOrAsyncAction(action, t -> t.perform(arg1, arg2, arg3, arg4));
    }

    @Override
    public <T extends Action> void performAction(Key<T> key, ActionPerformer<T> performer) {
        T action = getAction(key);
        doSyncOrAsyncAction(action, performer::perform);
    }

    @Override
    public <T extends UndoableAction0> void performAction0(T action, Object target) {
        didAction(action, target);
        doSyncOrAsyncAction(action, Action0::perform);
    }

    @Override
    public <T extends UndoableAction1<A>, A> void performAction1(T action, Object target, A arg) {
        didAction(action, target);
        doSyncOrAsyncAction(action, t -> t.perform(arg));
    }

    @Override
    public <T extends UndoableAction2<A1, A2>, A1, A2> void performAction2(T action, Object target, A1 arg1, A2 arg2) {
        didAction(action, target);
        doSyncOrAsyncAction(action, t -> t.perform(arg1, arg2));
    }

    @Override
    public <T extends UndoableAction3<A1, A2, A3>, A1, A2, A3> void performAction3(T action, Object target, A1 arg1, A2 arg2, A3 arg3) {
        didAction(action, target);
        doSyncOrAsyncAction(action, t -> t.perform(arg1, arg2, arg3));
    }

    @Override
    public <T extends UndoableAction4<A1, A2, A3, A4>, A1, A2, A3, A4> void performAction4(T action, Object target, A1 arg1, A2 arg2, A3 arg3, A4 arg4) {
        didAction(action, target);
        doSyncOrAsyncAction(action, t -> t.perform(arg1, arg2, arg3, arg4));
    }

    @Override
    public <T extends UndoableAction> void performAction(T action, Object target, ActionPerformer<T> performer) {
        didAction(action, target);
        doSyncOrAsyncAction(action, performer::perform);
    }

    @Override
    public void undoAction(Object target) {
        Stack<UndoableAction> actions = findObjectActionStack(didActions, target);
        if (actions == null || actions.empty()) {
            return;
        }
        UndoableAction action = actions.pop();
        action.undo();
        unDidAction(action, target);
    }

    @Override
    public void redoAction(Object target) {
        Stack<UndoableAction> actions = findObjectActionStack(unDidActions, target);
        if (actions == null || actions.empty()) {
            return;
        }
        UndoableAction action = actions.pop();
        action.redo();
        didAction(action, target);
    }

    @Override
    public void removeUndoableActions(Object target) {
        removeObjectActionStack(didActions, target);
        removeObjectActionStack(unDidActions, target);
    }

    @Override
    public Collection<Action> getActions() {
        return actionMap.values();
    }

    @SuppressWarnings("unchecked")
    @Override
    public  <T extends Action> T getAction(Key<T> key) {
        return (T) actionMap.get(key);
    }

    @Override
    public void removeActionIf(Predicate<Action> predicate) {
        List<Key<? extends Action>> removedKeys = new ArrayList<>();
        Iterator<Map.Entry<Key<? extends Action>, Action>> iterator = actionMap.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Key<? extends Action>, Action> next = iterator.next();
            if (predicate.test(next.getValue())) {
                iterator.remove();
                removedKeys.add(next.getKey());
            }
        }
        // 将移除掉的Action使用原来备份的首次注册的Action还原
        for (Key<? extends Action> key : removedKeys) {
            Action action = actionBackups.get(key);
            if (action == null) {
                continue;
            }
            actionMap.put(key, action);
        }
    }

    private void removeObjectActionStack(
            Map<WeakReference<Object>, Stack<UndoableAction>> map,
            Object target
    ) {
        Iterator<Map.Entry<WeakReference<Object>, Stack<UndoableAction>>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<WeakReference<Object>, Stack<UndoableAction>> next = iterator.next();
            if (next.getKey().get() == target) {
                next.getValue().clear();
                iterator.remove();
            }
        }
    }

    private Stack<UndoableAction> findObjectActionStack(
            Map<WeakReference<Object>, Stack<UndoableAction>> map,
            Object target
    ) {
        for (Map.Entry<WeakReference<Object>, Stack<UndoableAction>> entry : map.entrySet()) {
            if (entry.getKey().get() == target) {
                return entry.getValue();
            }
        }
        return null;
    }

    private <T extends UndoableAction> void didAction(T action, Object target) {
        Stack<UndoableAction> actionStack = findObjectActionStack(didActions, target);
        if (actionStack == null) {
            actionStack = new Stack<>();
            actionStack.push(action);
            didActions.put(new WeakReference<>(target), actionStack);
        } else {
            actionStack.push(action);
        }
    }

    private <T extends UndoableAction> void unDidAction(T action, Object target) {
        Stack<UndoableAction> actionStack = findObjectActionStack(unDidActions, target);
        if (actionStack == null) {
            actionStack = new Stack<>();
            actionStack.push(action);
            unDidActions.put(new WeakReference<>(target), actionStack);
        } else {
            actionStack.push(action);
        }
    }

    private <T extends Action> void doSyncOrAsyncAction(final T action, final Consumer<T> consumer) {
        if (action instanceof Asynchronous) {
            BackgroundTask.getInstance().execute(() -> {
                try {
                    consumer.accept(action);
                    ((Asynchronous) action).onSuccess();
                } catch (Throwable e) {
                    ((Asynchronous) action).onException(e);
                }
            });
        } else {
            consumer.accept(action);
        }
    }
}
