package com.rapid.framework.service;

import com.rapid.framework.Disposable;
import com.rapid.util.function.Consumer;

/**
 * 与ServiceManager不同，本类只具有简单的服务集成功能
 */
public interface ServiceIntegrator extends Disposable {
    /**
     * 注册Service
     * @param klass Service的类型
     * @param service Service
     */
    <T extends Service> void addService(Class<T> klass, T service);

    /**
     * 判断是否存在指定类型的服务
     * @param klass Service的类型
     */
    <T extends Service> boolean hasService(Class<T> klass);

    /**
     * 获取Service
     * @param klass Service类型
     */
    <T extends Service> T getService(Class<T> klass);

    /**
     * 获取Service
     * @param klass Service类型
     */
    <T extends Service> void withService(Class<T> klass, Consumer<T> consumer);
}
