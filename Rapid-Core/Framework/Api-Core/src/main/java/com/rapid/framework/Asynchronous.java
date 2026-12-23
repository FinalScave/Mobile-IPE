package com.rapid.framework;

/**
 * 异步组件标识，如果类有实现该接口，则调用组件接口时采用异步方式
 */
public interface Asynchronous {
    /**
     * 是否为密集型任务，如果是密集型任务将采用专门的线程池来执行
     * @return 如果是密集型任务，则返回true，否则false
     */
    default boolean isIntensive() {
        return false;
    }

    default void onSuccess() {}

    default void onException(Throwable e) {}
}
