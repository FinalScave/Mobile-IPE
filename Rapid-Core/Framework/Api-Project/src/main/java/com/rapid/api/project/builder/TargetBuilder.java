package com.rapid.api.project.builder;

import java.util.concurrent.ExecutorService;

/**
 * 制品对象构建器
 */
public interface TargetBuilder<T extends Target> {
    /**
     * 构建制品对象
     * @param target 制品对象
     * @param executor 线程池
     * @param callback 构建回调
     */
    void build(T target, ExecutorService executor, BuildingCallback<T> callback);

    interface BuildingCallback<T> {
        void onSuccess(T target);

        void onFailure(Throwable e);
    }
}
