package com.rapid.api.component.widget.window;

public interface StateRecoverable<T extends WindowState> {
    T getState();

    void loadState(T state);
}
