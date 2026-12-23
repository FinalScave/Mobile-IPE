package com.rapid.framework.data.registry;

import com.rapid.util.function.Consumer;
import com.rapid.util.function.Predicate;

import java.util.List;

/**
 * 基于列表的注册表
 */
public interface ListRegistry<T> extends Registry {
    /**
     * 添加指定项
     */
    void add(T item);

    /**
     * 获取指定索引处项目
     * @param index 索引
     */
    T get(int index);

    /**
     * 移除指定元素
     */
    boolean remove(T element);

    /**
     * 根据条件移除指定元素
     * @return 返回被移除的元素
     */
    List<T> removeIf(Predicate<T> predicate);

    /**
     * 根据条件查找指定元素
     * @param predicate 条件
     */
    T findIf(Predicate<T> predicate);

    /**
     * 替换原来的元素
     * @param index 欲替换的元素索引
     * @param newElement 新的元素
     * @return 是否替换成功
     */
    boolean replace(int index, T newElement);

    /**
     * 替换原来的元素
     * @param originElement 欲替换的元素
     * @param newElement 新的元素
     * @return 是否替换成功
     */
    boolean replace(T originElement, T newElement);

    /**
     * 获取所有项目
     */
    List<T> getAll();

    /**
     * 遍历元素
     * @param consumer 元素对象接收器
     */
    void forEach(Consumer<T> consumer);

    /**
     * 判断是否为空
     */
    boolean isEmpty();
}
