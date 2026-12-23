package com.rapid.api.lang.engine.element;

/**
 * @author Scave
 */
public interface CheckedRenameElement extends NamedElement {
    /**
     * 检查重命名是否正确
     * @param name 名称
     */
    boolean checkSetName(String name);
}
