package com.rapid.framework.document;

/**
 * 文档生成器
 */
public interface DocumentGenerator<T> {
    /**
     * 文档生成器
     * @param source 数据源
     * @param kind 文档类型
     * @param locale 语言类型(中文或英文)
     * @return 文档文本
     */
    String generate(T source, DocumentKind kind, Locale locale);
}
