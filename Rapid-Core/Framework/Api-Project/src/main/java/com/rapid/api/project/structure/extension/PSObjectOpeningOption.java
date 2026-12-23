package com.rapid.api.project.structure.extension;

import com.rapid.api.project.structure.PSObject;

/**
 * 工程结构对象的打开方式
 * @author Scave
 */
public interface PSObjectOpeningOption {
    /**
     * 获取打开方式的ID
     */
    String getId();

    /**
     * 获取打开方式的名称
     * @return 返回名称字符串
     */
    String getName();

    /**
     * 打开工程结构对象时调用该方法
     * @param object 欲打开的工程结构对象
     */
    void open(PSObject object);
}