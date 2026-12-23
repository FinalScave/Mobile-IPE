package com.rapid.api.logging;

import com.rapid.framework.data.link.HyperLink;

/**
 * 诊断信息
 * @author Scave
 */
public interface Diagnostic<S> {
    /**
     * 错误类
     */
    int KIND_ERROR = 0;
    /**
     * 警告类
     */
    int KIND_WARNING = 1;
    /**
     * 必要警告类
     */
    int KIND_MANDATORY_WARNING = 2;
    /**
     * 信息类
     */
    int KIND_NOTE = 3;
    /**
     * 其它类信息
     */
    int KIND_OTHER = 4;

    /**
     * 获取信息类型
     * @return 返回信息类型
     */
    int getKind();

    /**
     * 获取源文件信息
     * @return 返回源代码信息
     */
    S getSource();

    /**
     * 诊断的文件名称
     * @return 返回文件名称
     */
    String getName();

    /**
     * 获取行号
     * @return 返回对应行号
     */
    int getLineNumber();

    /**
     * 获取列号
     * @return 返回对应列号
     */
    int getColumnNumber();

    /**
     * 获取对应代码串
     * @return 返回对应代码串
     */
    String getCode();

    /**
     * 获取信息
     * @return 获取信息
     */
    String getMessage();

    /**
     * 转换为超链接对象
     * @return HyperLink对象
     */
    HyperLink asHyperLink();
}
