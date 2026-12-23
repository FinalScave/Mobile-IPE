package com.rapid.framework;

/**
 * 懒加载组件接口
 */
public interface LazyComponent {
    /**
     * 判断组件是否已经被初始化过
     * @return 如果已经初始化过，则返回true，否则返回false
     */
    boolean isInitialized();

    /**
     * 立即初始化组件
     */
    void initialize();
}
