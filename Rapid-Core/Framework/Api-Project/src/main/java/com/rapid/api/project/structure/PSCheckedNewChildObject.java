package com.rapid.api.project.structure;

/**
 * 支持添加儿子结构对象的结构对象接口
 */
public interface PSCheckedNewChildObject extends PSObject {
    /**
     * 添加儿子对象
     */
    boolean addChild(PSObject child);
}
