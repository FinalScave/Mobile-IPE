package com.rapid.framework.program.activation;

/**
 * 插件是否激活的决策器,每个决策器应该有对应的事件名称
 */
public interface Determiner {
    /**
     * 决策是否要激活
     * @param interpreter 条件表达式脚本解释器
     * @param conditionExpr 条件表达式语句
     * @return 如果确定要激活，则返回true，否则返回false
     */
    boolean shouldActivate(Interpreter interpreter, String conditionExpr);
}
