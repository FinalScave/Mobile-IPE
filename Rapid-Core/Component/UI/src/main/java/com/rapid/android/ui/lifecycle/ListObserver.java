package com.rapid.android.ui.lifecycle;

import androidx.lifecycle.Observer;

import java.util.List;

public interface ListObserver<T> extends Observer<List<T>> {
    @Override
    default void onChanged(List<T> list) {}

    default void onAddElement(int index, T element) {}

    default void onRemoveElement(int index, T element) {}

    default void onUpdateElement(int index, T element) {}
}
