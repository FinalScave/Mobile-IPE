package com.rapid.util;

import com.rapid.util.function.Predicate;

import java.util.List;

public interface Removable<T> {
    /**
     * 移除第一个满足条件的元素并返回
     * @param predicate 条件
     */
    T removeFirstIf(Predicate<T> predicate);

    /**
     * 移除所有满足条件的元素
     * @param predicate 条件
     */
    List<T> removeIf(Predicate<T> predicate);
}
