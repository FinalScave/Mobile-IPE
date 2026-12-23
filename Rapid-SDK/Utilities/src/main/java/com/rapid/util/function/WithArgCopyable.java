package com.rapid.util.function;

/**
 * 可进行对象拷贝的接口，但需要传入构造参数
 */
public interface WithArgCopyable<T, A> {
    /**
     * 将当前对象进行一次拷贝
     * @param arg 参数
     * @return 拷贝后的新对象
     */
    T copy(A arg);
}
