package com.rapid.framework.data;

/**
 * 具有ID的对象接口
 */
public interface HasId<T> {
    /**
     * 取当前对象的ID
     */
    T getId();
}
