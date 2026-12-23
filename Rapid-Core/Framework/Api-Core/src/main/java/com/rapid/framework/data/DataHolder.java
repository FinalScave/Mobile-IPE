package com.rapid.framework.data;

import com.rapid.framework.Disposable;
import com.rapid.framework.annotation.Experimental;
import com.rapid.util.function.Predicate2;

public interface DataHolder extends Disposable {
    <T> T getData(Key<T> key);

    <T> void putData(Key<T> key, T data);

    <T> void putLazyData(Key<T> key, LazyData<T> data);

    <T> void putWeakData(Key<T> key, T data);

    <T> void removeData(Key<T> key);

    void removeIf(Predicate2<Key<?>, Object> predicate);

    @Experimental
    <T> T getByType(Class<T> clazz);

    @Experimental
    <T> T getByTypeAndName(Class<T> clazz, String name);

    @Experimental(since = "1.0")
    void setOnDataUpdateListener(OnDataUpdateListener listener);

    @Experimental(since = "1.0")
    interface OnDataUpdateListener {
        <T> void onUpdate(Key<T> key, Object data);
    }
}
