package com.rapid.api.ext.app;

import android.content.Intent;

import androidx.collection.ArrayMap;

import com.rapid.api.component.page.ActivityResultCallback;
import com.rapid.api.component.widget.selector.FileSelector;
import com.rapid.framework.annotation.Desc;
import com.rapid.util.TypeUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class CallbackContext {
    public final static String TAG_ACTIVITY_RESULT = "activityResult";
    public final static String TAG_FILE_RESULT = "fileResult";

    private static class Holder {
        final static CallbackContext INSTANCE = new CallbackContext();
    }

    public static CallbackContext getInstance() {
        return Holder.INSTANCE;
    }

    private CallbackContext() {
        registerCallbackDispatcher(ActivityResultCallback.class, (callback, extraData, args) -> {
            // 请求码相同才回调
            if (Objects.equals(extraData, args[0])) {
                callback.onActivityResult((int) args[0], (int) args[1], (Intent) args[2]);
            }
        });
        registerCallbackDispatcher(FileSelector.FileCallback.class, (callback, extraData, args) -> {
            String path = (String) args[0];
            if (path == null) {
                return;
            }
            callback.onSelect(path);
        });
    }

    private final Map<@Desc("callback interface") Class<?>, CallbackDispatcher<?>>
            callbackDispatcherMap = new ArrayMap<>();
    private final List<InternalCallbackWrapper> callbacks = new ArrayList<>();

    /**
     * 为指定接口类型注册接口回调分发器
     * @param interfaceClass 回调接口类型
     * @param dispatcher 回调分发器
     */
    public <T> void registerCallbackDispatcher(Class<T> interfaceClass, CallbackDispatcher<T> dispatcher) {
        callbackDispatcherMap.put(interfaceClass, dispatcher);
    }

    /**
     * 向当前上下文中注册一个回调
     * @param tag 名称
     * @param requester 请求来源对象
     * @param callback 回调对象
     * @param extraData 附加的数据，该数据会在分发时向分发器回传
     */
    public void pushCallback(String tag, Object requester, Object callback, Object extraData) {
        removeCallback(tag, requester);
        CallbackScope scope = new CallbackScope(tag, requester);
        InternalCallbackWrapper wrapper = new InternalCallbackWrapper(scope, callback, extraData);
        callbacks.add(wrapper);
    }

    /**
     * 分发回调
     * @param interfaceClass 回调接口类型
     * @param tag 名称
     * @param requester 请求来源对象
     * @param args 参数
     */
    public void dispatch(Class<?> interfaceClass, String tag, Object requester, Object... args) {
        CallbackDispatcher<?> dispatcher = findDispatcher(interfaceClass);
        if (dispatcher == null) {
            return;
        }
        CallbackScope scope = new CallbackScope(tag, requester);
        List<InternalCallbackWrapper> scopedCallbacks = removeTriggeredCallbacks(scope, interfaceClass);
        for (InternalCallbackWrapper wrapper : scopedCallbacks) {
            dispatcher.dispatch(TypeUtils.cast(wrapper.callback), wrapper.extraData, args);
        }
    }

    @SuppressWarnings("unchecked")
    private <T> CallbackDispatcher<T> findDispatcher(Class<T> interfaceClass) {
        for (Map.Entry<Class<?>, CallbackDispatcher<?>> entry : callbackDispatcherMap.entrySet()) {
            if (entry.getKey() == interfaceClass) {
                return (CallbackDispatcher<T>) entry.getValue();
            }
        }
        return null;
    }

    private List<InternalCallbackWrapper> removeTriggeredCallbacks(CallbackScope scope, Class<?> interfaceClass) {
        List<InternalCallbackWrapper> result = new ArrayList<>();
        Iterator<InternalCallbackWrapper> iterator = callbacks.iterator();
        while (iterator.hasNext()) {
            InternalCallbackWrapper wrapper = iterator.next();
            if (wrapper.scope.equals(scope) && interfaceClass.isAssignableFrom(wrapper.callback.getClass())) {
                iterator.remove();
                wrapper.scope.tag = null;
                wrapper.scope.requester = null;
                wrapper.scope = null;
                result.add(wrapper);
            }
        }
        return result;
    }

    private void removeCallback(String tag, Object requester) {
        CallbackScope scope = new CallbackScope(tag, requester);
        Iterator<InternalCallbackWrapper> iterator = callbacks.iterator();
        while (iterator.hasNext()) {
            InternalCallbackWrapper wrapper = iterator.next();
            if (wrapper.scope.equals(scope)) {
                iterator.remove();
                wrapper.scope.tag = null;
                wrapper.scope.requester = null;
                wrapper.scope = null;
            }
        }
    }

    static class InternalCallbackWrapper {
        CallbackScope scope;
        Object callback;
        Object extraData;

        public InternalCallbackWrapper(CallbackScope scope, Object callback, Object extraData) {
            this.scope = scope;
            this.callback = callback;
            this.extraData = extraData;
        }
    }

    static final class CallbackScope {
        String tag;
        Object requester;

        public CallbackScope(String tag, Object requester) {
            this.tag = tag;
            this.requester = requester;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            CallbackScope that = (CallbackScope) o;
            return Objects.equals(tag, that.tag) && Objects.equals(requester, that.requester);
        }

        @Override
        public int hashCode() {
            return Objects.hash(tag, requester);
        }
    }

    public interface CallbackDispatcher<T> {
        /**
         * 分发回调
         * @param callback 回调接口实现对象
         * @param extraData 注册时传入的附加数据
         * @param args 参数
         */
        void dispatch(T callback, Object extraData, Object... args);
    }
}
