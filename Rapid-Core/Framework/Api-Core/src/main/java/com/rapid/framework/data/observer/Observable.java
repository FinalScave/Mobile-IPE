package com.rapid.framework.data.observer;

import com.rapid.framework.Disposable;

public interface Observable<T> extends Disposable {
    void addObserver(Observer<T> observer);

    void notifyObservers(T data);
}
