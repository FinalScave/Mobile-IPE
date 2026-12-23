package com.rapid.framework.data.observer;

import java.util.ArrayList;
import java.util.List;

public class DefaultObservable<T> implements Observable<T> {
    protected List<Observer<T>> observers = new ArrayList<>();

    @Override
    public void addObserver(Observer<T> observer) {
        if (observers.contains(observer)) {
            return;
        }
        observers.add(observer);
    }

    @Override
    public void notifyObservers(T data) {
        for (Observer<T> observer : observers) {
            observer.onUpdate(data);
        }
    }

    @Override
    public void dispose() {
        observers.clear();
    }
}
