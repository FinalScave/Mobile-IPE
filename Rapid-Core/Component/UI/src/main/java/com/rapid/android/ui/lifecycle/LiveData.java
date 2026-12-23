package com.rapid.android.ui.lifecycle;

import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.Observer;

import java.util.Objects;

/**
 * Created by Scave on 2024/9/29
 */
public class LiveData<T> extends AbsLiveData<T> {
    // 设置相同值是否触发Observer事件
    private boolean mDispatchWhenSetSameValue = false;
    // 设置空值时是否触发Observer事件
    private boolean mDispatchWhenSetNull = true;

    public static <T> LiveData<T> createNullable() {
        return new LiveData<>(null, false, true);
    }

    public static <T> LiveData<T> createNonNull() {
        return new LiveData<>(null, false, false);
    }

    public static <T> LiveData<T> createNonNull(T initialValue) {
        return new LiveData<>(initialValue, false, false);
    }

    public LiveData(T value) {
        super(value);
    }

    public LiveData(T value, boolean dispatchWhenSetSameValue) {
        super(value);
        this.mDispatchWhenSetSameValue = dispatchWhenSetSameValue;
    }

    public LiveData(T value, boolean dispatchWhenSetSameValue, boolean dispatchWhenSetNull) {
        super(value);
        this.mDispatchWhenSetSameValue = dispatchWhenSetSameValue;
        this.mDispatchWhenSetNull = dispatchWhenSetNull;
    }

    @Override
    void considerNotify(AbsLiveData<T>.ObserverWrapper observer) {
        if (!mDispatchWhenSetNull && mData == null) {
            return;
        }
        super.considerNotify(observer);
    }

    @MainThread
    @Override
    public void setValue(T value) {
        if (!mDispatchWhenSetSameValue && Objects.equals(value, mData)) {
            return;
        }
        super.setValue(value);
    }

    @Override
    public void postValue(T value) {
        super.postValue(value);
    }

    public boolean is(T value) {
        return mData == value;
    }

    public boolean isNot(T value) {
        return mData != value;
    }
}
