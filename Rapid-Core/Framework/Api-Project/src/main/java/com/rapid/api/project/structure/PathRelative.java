package com.rapid.api.project.structure;

/**
 * Created by Scave on 2024/3/31
 */
public interface PathRelative {
    /**
     * 获取相对于指定target的相对路径
     * @param target 目标文件
     * @return 相对路径
     */
    String relativeTo(PSObject target);
}
