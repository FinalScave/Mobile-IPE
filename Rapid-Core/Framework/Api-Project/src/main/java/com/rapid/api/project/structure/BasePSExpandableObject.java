package com.rapid.api.project.structure;

import com.rapid.api.project.structure.extension.PSObjectExpansionCase;
import com.rapid.framework.vfs.VirtualFile;

import java.util.List;

/**
 * 可展开的工程结构对象
 * @author Scave
 */
public abstract class BasePSExpandableObject extends BasePSObject implements PSExpandableObject {

    private PSObjectExpansionCase extraExpandAction;

    public BasePSExpandableObject(VirtualFile virtualFile) {
        super(virtualFile);
    }

    /**
     * 判断是否存在额外的展开操作
     * @return 如果有则返回true，否则false
     */
    @Override
    public final boolean hasExtraExpansionCase() {
        return extraExpandAction != null;
    }

    /**
     * 获取额外的展开操作
     * @return PSObjectExpandAction
     */
    @Override
    public final PSObjectExpansionCase getExtraExpansionCase() {
        return extraExpandAction;
    }

    /**
     * 设置额外的展开操作
     * @param action PSObjectExpandAction
     */
    @Override
    public final void setExtraExpansionCase(PSObjectExpansionCase action) {
        this.extraExpandAction = action;
    }

    /**
     * 获取可展开对象的所有子对象
     * @param filters 过滤器集
     * @return 返回子对象集合
     */
    @Override
    public final List<? extends PSObject> getChildren(List<PSObjectFilter> filters) {
        if (extraExpandAction != null) {
            return extraExpandAction.getChildren(this, filters);
        } else {
            return listChildren(filters);
        }
    }

    /**
     * 给子类用的
     * @return 子对象集合
     */
    public abstract List<? extends PSObject> listChildren(List<PSObjectFilter> filters);

    @Override
    public boolean sortChildren() {
        if (hasExtraExpansionCase()) {
            return extraExpandAction.sortChildren();
        }
        return true;
    }

    @Override
    public boolean useCache() {
        if (hasExtraExpansionCase()) {
            return extraExpandAction.useCache();
        }
        return true;
    }

    protected final boolean canAccept(PSObject psObject, List<PSObjectFilter> filters) {
        if (filters == null || filters.isEmpty()) {
            return true;
        }
        for (PSObjectFilter filter : filters) {
            if (!filter.test(psObject)) {
                return false;
            }
        }
        return true;
    }
}
