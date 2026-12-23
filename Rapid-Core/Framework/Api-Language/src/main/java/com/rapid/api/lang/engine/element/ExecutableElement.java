package com.rapid.api.lang.engine.element;

import java.util.List;

/**
 * Executable
 * @author Scave
 */
public interface ExecutableElement extends NamedElement {
    /**
     * 获取参数
     */
    List<? extends VariableElement> getParameters();

    /**
     * 获取返回值类型
     */
    TypeElement getReturnType();
}
