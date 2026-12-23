package com.rapid.api.project.structure;

import com.rapid.api.project.structure.extension.PSObjectExpansionCase;

import java.util.List;

/**
 * 可展开的工程结构对象
 * @author Scave
 */
public interface PSExpandableObject extends PSObject {
    /**
     * 判断是否存在额外的展开操作
     * @return 如果有则返回true，否则false
     */
    boolean hasExtraExpansionCase();

    /**
     * 获取额外的展开操作
     * @return PSObjectExpandAction
     */
    PSObjectExpansionCase getExtraExpansionCase();

    /**
     * 设置额外的展开操作
     * @param action PSObjectExpandAction
     */
    void setExtraExpansionCase(PSObjectExpansionCase action);

    /**
     * 获取可展开对象的所有子对象
     * @param filters 过滤器集
     * @return 返回子对象集合
     */
    List<? extends PSObject> getChildren(List<PSObjectFilter> filters);

    /**
     * 是否对子对象进行排序
     * @return true or false
     */
    boolean sortChildren();

    /**
     * 是否使用缓存
     * @return true or false
     */
    boolean useCache();
}
