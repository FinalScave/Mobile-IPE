package com.rapid.framework.data;

import android.util.ArrayMap;

import com.rapid.util.TypeUtils;
import com.rapid.util.function.Predicate2;

import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * 数据持有者
 * 所有数据都通过该类进行读写
 */
public class DefaultDataHolder implements DataHolder {
    private Map<Key<?>, Object> dataMap = new ArrayMap<>();
    private OnDataUpdateListener listener;

    @Override
    public synchronized <T> T getData(Key<T> key) {
        Object obj = dataMap.get(key);
        if (obj != null) {
            if (obj instanceof WeakReference) {
                obj = ((WeakReference<?>) obj).get();
            } else if (obj instanceof LazyData) {
                obj = ((LazyData<?>) obj).getValue();
            }
            return TypeUtils.cast(obj);
        }
        return null;
    }

    @Override
    public synchronized <T> void putData(Key<T> key, T data) {
        dataMap.put(key, data);
        if (listener != null) {
            listener.onUpdate(key, data);
        }
    }

    @Override
    public synchronized <T> void putLazyData(Key<T> key, LazyData<T> data) {
        dataMap.put(key, data);
        if (listener != null) {
            listener.onUpdate(key, data);
        }
    }

    @Override
    public synchronized <T> void putWeakData(Key<T> key, T data) {
        dataMap.put(key, new WeakReference<>(data));
        if (listener != null) {
            listener.onUpdate(key, data);
        }
    }

    @Override
    public synchronized <T> void removeData(Key<T> key) {
        dataMap.remove(key);
        if (listener != null) {
            listener.onUpdate(key, null);
        }
    }

    @Override
    public synchronized void removeIf(Predicate2<Key<?>, Object> predicate) {
        Iterator<Map.Entry<Key<?>, Object>> iterator = dataMap.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Key<?>, Object> next = iterator.next();
            if (predicate.test(next.getKey(), next.getValue())) {
                iterator.remove();
            }
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T getByType(Class<T> clazz) {
        for (Map.Entry<Key<?>, Object> entry : dataMap.entrySet()) {
            Object value = entry.getValue();
            if (value == null) {
                return null;
            }
            if (entry.getKey().interfaceClass == clazz) {
                if (value instanceof WeakReference) {
                    value = ((WeakReference<?>) value).get();
                }
                return (T) value;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T getByTypeAndName(Class<T> clazz, String name) {
        Set<Map.Entry<Key<?>, Object>> entries = dataMap.entrySet();
        for (Map.Entry<Key<?>, Object> entry : entries) {
            Object value = entry.getValue();
            if (value == null) {
                return null;
            }
            if (entry.getKey().interfaceClass == clazz && name.equals(entry.getKey().identifier)) {
                if (value instanceof WeakReference) {
                    value = ((WeakReference<?>) value).get();
                }
                return (T) value;
            }
        }
        return null;
    }

    @Override
    public void setOnDataUpdateListener(OnDataUpdateListener listener) {
        if (this.listener != null) {
            throw new IllegalStateException("OnDataUpdateListener cannot be set by second time");
        }
        this.listener = listener;
    }

    @Override
    public void dispose() {
        dataMap.clear();
        dataMap = null;
    }
}
