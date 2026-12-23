package cn.tiecode.api.android.provider;

import cn.tiecode.compiler.component.TCSourceMapping;

public interface ExceptionTranslator {
    /**
     * 获取翻译后的异常名称
     */
    String getTranslationName();

    /**
     * 获取翻译后的信息
     * @param message 翻译之前的信息
     * @return 翻译后的信息
     */
    String getTranslationMessage(String message, TCSourceMapping maps);
}
