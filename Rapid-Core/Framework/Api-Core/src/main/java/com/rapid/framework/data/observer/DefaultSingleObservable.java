package com.rapid.framework.data.observer;

public class DefaultSingleObservable<T> implements SingleObservable<T> {
    protected Observer<T> observer = null;

    @Override
    public void setObserver(Observer<T> observer) {
        this.observer = observer;
    }

    @Override
    public void notifyObserver(T data) {
        if (observer != null) {
            observer.onUpdate(data);
        }
    }

    @Override
    public void dispose() {
        this.observer = null;
    }
}
