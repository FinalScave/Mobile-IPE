package com.rapid.api.lang.engine.element;

/**
 * Variable
 */
public interface VariableElement extends NamedElement {
    /**
     * 获取其类型
     */
    TypeElement getType();

    /**
     * 获取其常量值
     * @return 常量值
     */
    Object getConstValue();
}
