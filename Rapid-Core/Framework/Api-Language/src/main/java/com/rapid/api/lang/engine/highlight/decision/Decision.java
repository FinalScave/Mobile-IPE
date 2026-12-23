package com.rapid.api.lang.engine.highlight.decision;

import com.rapid.api.lang.engine.highlight.token.TokenModel;

/**
 * 一个高亮决策
 * @author Scave
 */
public interface Decision<E> {
    /**
     * 决策并返回决策结果
     * @param model Token模型
     * @param env 当前决策环境
     * @return 决策结果
     */
    Iterable<DecisionResult> decide(TokenModel model, E env);
}
