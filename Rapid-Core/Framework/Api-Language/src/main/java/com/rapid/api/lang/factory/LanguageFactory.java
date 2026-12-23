package com.rapid.api.lang.factory;

import com.rapid.api.lang.Language;

/**
 * 语言工厂类
 * 用于创建语言实例
 */
public interface LanguageFactory {

    /**
     * 获取语言ID
     */
    String getLanguageId();

    /**
     * 获取关联的文件类型
     */
    String getAssociateFileType();

    /**
     * 新建语言实例
     */
    Language newLanguage();
}
