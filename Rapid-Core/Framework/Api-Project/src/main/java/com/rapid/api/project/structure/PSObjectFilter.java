package com.rapid.api.project.structure;

/**
 * 工程结构对象展开过滤器
 * @author Scave
 */
public interface PSObjectFilter {
    /**
     * 判断是否应该过滤掉
     * @param psObject 当前工程结构对象
     * @return 需要过滤则返回真，否则返回假
     */
    boolean test(PSObject psObject);
}
