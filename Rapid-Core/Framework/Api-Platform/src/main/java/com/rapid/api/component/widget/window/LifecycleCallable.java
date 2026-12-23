package com.rapid.api.component.widget.window;

/**
 * 可捕捉生命周期的视图接口
 * @author Scave
 */
public interface LifecycleCallable {

    /**
     * Activity 失去激活
     */
    void onPause();

    /**
     * Activity 激活
     */
    void onResume();
}
