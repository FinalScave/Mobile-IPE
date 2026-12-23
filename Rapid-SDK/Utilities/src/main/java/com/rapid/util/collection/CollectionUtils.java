package com.rapid.util.collection;

import com.rapid.util.function.Copyable;
import com.rapid.util.function.Filter;
import com.rapid.util.function.Function;
import com.rapid.util.function.Predicate;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * 集合工具类
 * @author Scave
 */
public final class CollectionUtils {
    /**
     * 判断集合是否为空，此处为空包含两种情况:
     * <ul>
     *     <li>为空对象</li>
     *     <li>长度为0</li>
     * </ul>
     * @param collection 欲判断的集合对象
     * @return 如果为空则返回true，不为空则返回false
     */
    public static boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }

    /**
     * 判断集合是否包含指定内容
     * @param collection 欲判断集合
     * @param predicate 判断逻辑
     */
    public static <T> boolean hasAny(Collection<T> collection, Predicate<T> predicate) {
        for (T t : collection) {
            if (predicate.test(t)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 根据条件移除集合中满足条件的第一个元素
     * @param collection 欲处理集合
     * @param predicate 判断条件
     */
    public static <T> T removeFirst(Collection<T> collection, Predicate<T> predicate) {
        Iterator<T> iterator = collection.iterator();
        while (iterator.hasNext()) {
            T next = iterator.next();
            if (predicate.test(next)) {
                iterator.remove();
                return next;
            }
        }
        return null;
    }

    /**
     * 根据条件移除集合中满足条件的所有元素
     * @param collection 欲处理集合
     * @param predicate 判断条件
     */
    public static <T> void removeAll(Collection<T> collection, Predicate<T> predicate) {
        Iterator<T> iterator = collection.iterator();
        while (iterator.hasNext()) {
            if (predicate.test(iterator.next())) {
                iterator.remove();
            }
        }
    }

    /**
     * 根据条件查找集合中满足条件的第一个元素
     * @param collection 欲处理集合
     * @param predicate 判断条件
     */
    public static <T> T findFirst(Collection<T> collection, Predicate<T> predicate) {
        for (T element : collection) {
            if (predicate.test(element)) {
                return element;
            }
        }
        return null;
    }

    /**
     * 根据条件查找集合中满足条件的第一个元素索引
     * @param list 欲处理集合
     * @param predicate 判断条件
     */
    public static <T> int findFirstIndex(List<T> list, Predicate<T> predicate) {
        for (int i = 0; i < list.size(); i++) {
            T element = list.get(i);
            if (predicate.test(element)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * 获取两个集合拼接的结果（不改变原集合）
     */
    public static <T> List<T> combineLists(List<T> list1, List<T> list2) {
        if (list1 == null && list2 == null) {
            return null;
        }
        if (list1 != null && list2 == null) {
            return list1;
        }
        if (list1 == null && list2 != null) {
            return list2;
        }
        ArrayList<T> result = new ArrayList<>(list1);
        result.addAll(list2);
        return result;
    }

    /**
     * 对可拷贝对象列表进行拷贝
     * @param originList 原始列表
     * @return 返回所有对象拷贝过后的新列表
     */
    @SuppressWarnings("unchecked")
    public static <T extends Copyable<?>> List<T> deepCopy(List<T> originList) {
        List<T> result = new ArrayList<>();
        for (T t : originList) {
            result.add((T) t.copy());
        }
        return result;
    }

    /**
     * 进行List转换
     * @param sourceArray 源数组
     * @param function 转换函数
     */
    public static <T, R> List<R> convert(T[] sourceArray, Function<T, R> function) {
        return convert(sourceArray, function, null);
    }

    /**
     * 进行List转换
     * @param sourceArray 源数组
     * @param function 转换函数
     * @param filter 过滤器
     */
    public static <T, R> List<R> convert(T[] sourceArray, Function<T, R> function, Filter<R> filter) {
        if (sourceArray == null) {
            return null;
        }
        List<R> result = new ArrayList<>();
        for (T t : sourceArray) {
            R applied = function.apply(t);
            if (filter != null && !filter.accept(applied)) {
                continue;
            }
            result.add(applied);
        }
        return result;
    }

    /**
     * 进行List转换
     * @param sourceList 源List
     * @param function 转换函数
     */
    public static <T, R> List<R> convert(List<T> sourceList, Function<T, R> function) {
        if (sourceList == null) {
            return null;
        }
        List<R> result = new ArrayList<>();
        for (T t : sourceList) {
            result.add(function.apply(t));
        }
        return result;
    }
}
