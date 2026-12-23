package com.rapid.util.function;

/**
 * 可进行对象拷贝的接口
 */
public interface Copyable<T> {
    /**
     * 将当前对象进行一次拷贝
     * @return 拷贝后的新对象
     */
    T copy();
}
