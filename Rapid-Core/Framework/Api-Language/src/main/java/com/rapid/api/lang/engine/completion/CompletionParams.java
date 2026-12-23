package com.rapid.api.lang.engine.completion;

import com.rapid.api.lang.engine.baseModel.CursorParams;

/**
 * 代码补全请求参数
 * @author Scave
 */
public class CompletionParams extends CursorParams {
    /**
     * 当前代码文档的内容
     */
    public String content;
    /**
     * partial
     */
    public String partial;
    /**
     * 触发字符
     */
    public char triggerChar;
}
