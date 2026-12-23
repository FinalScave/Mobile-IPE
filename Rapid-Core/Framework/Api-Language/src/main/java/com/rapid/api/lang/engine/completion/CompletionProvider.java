package com.rapid.api.lang.engine.completion;

import com.rapid.api.lang.engine.CancellationToken;

/**
 * 代码补全引擎
 */
public interface CompletionProvider {
    /**
     * 获取代码提示项
     *
     * @param params 代码补全参数
     * @param result 结果
     */
    void complete(CompletionParams params, CompletionResult result, CancellationToken token);

    /**
     * 当鼠标滚动到指定代码补全项时会触发该方法对CompletionItem做一次详细的处理（如override）
     */
    void resolve(CompletionItem item);
}
