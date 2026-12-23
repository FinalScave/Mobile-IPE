package com.rapid.framework;

import com.rapid.framework.action.Action;
import com.rapid.framework.action.Action0;
import com.rapid.framework.action.Action1;
import com.rapid.framework.action.Action2;
import com.rapid.framework.action.Action3;
import com.rapid.framework.action.Action4;
import com.rapid.framework.action.ActionManager;
import com.rapid.framework.action.DefaultActionManager;
import com.rapid.framework.action.UndoableAction;
import com.rapid.framework.action.UndoableAction0;
import com.rapid.framework.action.UndoableAction1;
import com.rapid.framework.action.UndoableAction2;
import com.rapid.framework.action.UndoableAction3;
import com.rapid.framework.action.UndoableAction4;
import com.rapid.framework.data.DataHolder;
import com.rapid.framework.data.DefaultDataHolder;
import com.rapid.framework.data.Key;
import com.rapid.framework.data.LazyData;
import com.rapid.framework.data.SharedPreferences;
import com.rapid.framework.data.SharedPreferencesImpl;
import com.rapid.framework.data.SystemPath;
import com.rapid.framework.data.notification.DefaultNotificationManager;
import com.rapid.framework.data.notification.NotificationManager;
import com.rapid.framework.event.Event;
import com.rapid.framework.event.EventManager;
import com.rapid.framework.service.DefaultServiceManager;
import com.rapid.framework.service.Service;
import com.rapid.framework.service.ServiceManager;
import com.rapid.util.Pair;
import com.rapid.util.function.Consumer;
import com.rapid.util.function.Predicate;

import java.util.ArrayList;
import java.util.List;

/**
 * 平台框架实现类，由于该实现运行于移动端，故此处作为唯一的实现，避免内存压力过大。
 * 当该类迁移到PC端时，可做扁平化实现，将环境中数据和组件分发到各大单元框架中去
 *
 * @author Scave
 */
public class Rapid extends BaseEventFramework implements ContextFramework {
    public final static int UNIQUE_ID = 0;
    public final static String UNIQUE_NAME = "global";
    /**
     * 由于本类使用频率非常高，不存在需要懒加载的情况，故此处直接使用饿汉式单例
     */
    private static final Rapid INSTANCE = new Rapid();

    // 由于Framework数量不可能过多，此处使用List节省空间
    private final List<Pair<Key<? extends Framework>, Framework>> frameworkMap = new ArrayList<>();
    private final DataHolder dataHolder;
    private final ActionManager actionManager;
    private final ServiceManager serviceManager;
    private SystemPath systemPath;
    private final NotificationManager notificationManager;
    private SharedPreferences sharedPreferences;

    protected Rapid() {
        super();
        this.dataHolder = new DefaultDataHolder();
        this.notificationManager = new DefaultNotificationManager();
        this.actionManager = new DefaultActionManager();
        this.serviceManager = new DefaultServiceManager();
    }

    public static Rapid getInstance() {
        return INSTANCE;
    }

    @Override
    public String getIdentifier() {
        return UNIQUE_NAME;
    }

    @Override
    public <E extends Event> void dispatchEvent(Key<E> key, EventManager.EventDispatcher<E> dispatcher) {
        super.dispatchEvent(key, dispatcher);
        // 对于MultiFramework，要继续向下分发事件
        // 不考虑Framework并发读写的问题
        for (Pair<Key<? extends Framework>, Framework> pair : frameworkMap) {
            Framework framework = pair.value;
            if (framework instanceof MultiFramework) {
                Framework active = ((MultiFramework<?>) framework).getActive();
                if (active instanceof EventFramework) {
                    ((EventFramework) active).dispatchEvent(key, dispatcher);
                }
            }
        }
    }

    @Override
    public <T> void putData(Key<T> key, T data) {
        dataHolder.putData(key, data);
    }

    @Override
    public <T> void putLazyData(Key<T> key, LazyData<T> data) {
        dataHolder.putLazyData(key, data);
    }

    @Override
    public <T> void putWeakData(Key<T> key, T data) {
        dataHolder.putWeakData(key, data);
    }

    @Override
    public <T> void removeData(Key<T> key) {
        dataHolder.removeData(key);
    }

    @Override
    public <T> T getData(Key<T> key) {
        return dataHolder.getData(key);
    }

    @Override
    public <T extends Action> void registerAction(Key<T> key, T action) {
        actionManager.registerAction(key, action);
    }

    @Override
    public <T extends Action> void removeAction(Key<T> key) {
        actionManager.removeAction(key);
    }

    @Override
    public <T extends Action0> void performAction0(Key<T> key) {
        actionManager.performAction0(key);
    }

    @Override
    public <T extends Action1<A>, A> void performAction1(Key<T> key, A arg) {
        actionManager.performAction1(key, arg);
    }

    @Override
    public <T extends Action2<A1, A2>, A1, A2> void performAction2(Key<T> key, A1 arg1, A2 arg2) {
        actionManager.performAction2(key, arg1, arg2);
    }

    @Override
    public <T extends Action3<A1, A2, A3>, A1, A2, A3> void performAction3(
            Key<T> key, A1 arg1, A2 arg2, A3 arg3) {
        actionManager.performAction3(key, arg1, arg2, arg3);
    }

    @Override
    public <T extends Action4<A1, A2, A3, A4>, A1, A2, A3, A4> void performAction4(
            Key<T> key, A1 arg1, A2 arg2, A3 arg3, A4 arg4) {
        actionManager.performAction4(key, arg1, arg2, arg3, arg4);
    }

    @Override
    public <T extends Action> void performAction(Key<T> key, ActionManager.ActionPerformer<T> performer) {
        actionManager.performAction(key, performer);
    }

    @Override
    public <T extends UndoableAction0> void performAction0(T action, Object target) {
        actionManager.performAction0(action, target);
    }

    @Override
    public <T extends UndoableAction1<A>, A> void performAction1(T action, Object target, A arg) {
        actionManager.performAction1(action, target, arg);
    }

    @Override
    public <T extends UndoableAction2<A1, A2>, A1, A2> void performAction2(T action, Object target, A1 arg1, A2 arg2) {
        actionManager.performAction2(action, target, arg1, arg2);
    }

    @Override
    public <T extends UndoableAction3<A1, A2, A3>, A1, A2, A3> void performAction3(
            T action, Object target, A1 arg1, A2 arg2, A3 arg3) {
        actionManager.performAction3(action, target, arg1, arg2, arg3);
    }

    @Override
    public <T extends UndoableAction4<A1, A2, A3, A4>, A1, A2, A3, A4> void performAction4(
            T action, Object target, A1 arg1, A2 arg2, A3 arg3, A4 arg4) {
        actionManager.performAction4(action, target, arg1, arg2, arg3, arg4);
    }

    @Override
    public <T extends UndoableAction> void performAction(T action, Object target, ActionManager.ActionPerformer<T> performer) {
        actionManager.performAction(action, target, performer);
    }

    @Override
    public void undoAction(Object target) {
        actionManager.undoAction(target);
    }

    @Override
    public void redoAction(Object target) {
        actionManager.redoAction(target);
    }

    @Override
    public void removeActionIf(Predicate<Action> predicate) {
        actionManager.removeActionIf(predicate);
    }

    @Override
    public synchronized <T extends Service> void registerService(Key<T> key, T provider) {
        serviceManager.registerService(key, provider);
    }

    @Override
    public <T extends Service> boolean hasService(Key<T> key) {
        return serviceManager.hasService(key);
    }

    @Override
    public <T extends Service> T getService(Key<T> key) {
        return serviceManager.getService(key);
    }

    @Override
    public <T extends Service> void withService(Key<T> key, Consumer<T> consumer) {
        serviceManager.withService(key, consumer);
    }

    @Override
    public void forEachService(Consumer<Service> consumer) {
        serviceManager.forEachService(consumer);
    }

    @Override
    public DataHolder getDataHolder() {
        return dataHolder;
    }

    @Override
    public NotificationManager getNotificationManager() {
        return notificationManager;
    }

    @Override
    public SharedPreferences getSharedPreferences() {
        if (sharedPreferences == null) {
            if (systemPath == null) {
                throw new IllegalStateException("must set SystemPath first");
            }
            sharedPreferences = new SharedPreferencesImpl(systemPath.getConfigFilePath());
        }
        return sharedPreferences;
    }

    @Override
    public void setSystemPath(SystemPath path) {
        if (path == null) {
            throw new IllegalArgumentException("SystemPath cannot be null");
        }
        // SystemPath只允许设置一次
        if (this.systemPath != null) {
            throw new IllegalStateException("SystemPath cannot be set again");
        }
        this.systemPath = path;
    }

    @Override
    public SystemPath getSystemPath() {
        if (systemPath == null) {
            throw new IllegalStateException("must set SystemPath first!");
        }
        return systemPath;
    }

    @Override
    public <F extends Framework> F getFramework(Key<F> key) {
        return findFramework(key);
    }

    @Override
    public <F extends Framework, M extends MultiFramework<F>> F getFramework(Key<M> key, String identifier) {
        M parent = findFramework(key);
        if (parent == null) {
            return null;
        }
        return parent.getFramework(identifier);
    }

    @Override
    public <F extends Framework> void registerFramework(Key<F> key, F framework) {
        Pair<Key<? extends Framework>, Framework> exists = findFrameworkPair(key);
        if (exists == null) {
            frameworkMap.add(new Pair<>(key, framework));
        } else {
            exists.setValue(framework);
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        frameworkMap.clear();
        dataHolder.dispose();
        actionManager.dispose();
        serviceManager.dispose();
    }

    private <F extends Framework> Pair<Key<? extends Framework>, Framework> findFrameworkPair(Key<F> key) {
        for (Pair<Key<? extends Framework>, Framework> pair : frameworkMap) {
            if (pair.key == key) {
                return pair;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private <F extends Framework> F findFramework(Key<F> key) {
        Pair<Key<? extends Framework>, Framework> pair = findFrameworkPair(key);
        if (pair == null) {
            return null;
        }
        return (F) pair.value;
    }
}
