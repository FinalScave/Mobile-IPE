package com.rapid.api.project.structure.extension;

import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.PSObjectFilter;

import java.util.List;

/**
 * 工程结构对象展开动作接口
 * @author Scave
 */
public interface PSObjectExpansionCase {
    /**
     * 判断是否对子结构对象进行排序
     * @return 需要排序返回true，否则返回false
     */
    boolean sortChildren();

    /**
     * 是否使用缓存
     * @return 使用缓存则返回true，否则false
     */
    boolean useCache();

    /**
     * 获取子对象集合
     * @param psObject 当前工程结构对象
     * @return 返回子对象集合
     */
    List<? extends PSObject> getChildren(PSObject psObject, List<PSObjectFilter> filters);
}
