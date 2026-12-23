package com.rapid.api.project.structure;

/**
 * 支持删除的结构对象接口
 */
public interface PSCheckedDeleteObject extends PSObject {
    /**
     * 删除文件
     */
    boolean delete();
}
