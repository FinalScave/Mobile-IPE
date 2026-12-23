package com.rapid.api.lang.engine.element;

/**
 * Named element
 * @author Scave
 */
public interface NamedElement extends Element {
    /**
     * 获取名称
     */
    String getName();

    /**
     * 设置新名称
     * @param newName 新的名称
     */
    //Element setName(String newName);
}
