package com.rapid.framework.extension.assembly;

/**
 * 数据装配器接口
 */
public interface Assembler<T> {
    /**
     * 根据条件装配数据
     *
     * @param unitId     所处框架单元ID
     * @param identifier 单元标识符
     * @return 应当装配的数据
     */
    T assemble(int unitId, String identifier);
}
