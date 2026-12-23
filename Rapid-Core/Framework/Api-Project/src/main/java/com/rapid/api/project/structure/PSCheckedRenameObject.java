package com.rapid.api.project.structure;

/**
 * 支持重命名的结构对象接口
 */
public interface PSCheckedRenameObject extends PSObject {

    /**
     * 重命名
     * @param newName 新的名称
     */
    void rename(String newName) throws Exception;
}
