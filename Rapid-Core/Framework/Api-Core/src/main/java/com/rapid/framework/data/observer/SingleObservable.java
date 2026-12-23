package com.rapid.framework.data.observer;

import com.rapid.framework.Disposable;

public interface SingleObservable<T> extends Disposable {
    void setObserver(Observer<T> observer);

    void notifyObserver(T data);
}
