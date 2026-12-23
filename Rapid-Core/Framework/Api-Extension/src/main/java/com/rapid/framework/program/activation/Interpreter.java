package com.rapid.framework.program.activation;

/**
 * 解释器,用于解释执行插件激活的条件表达式
 */
public interface Interpreter {
    /**
     * 为解释器注入一个环境变量
     * @param varName 变量名称
     * @param value 需要注入的值
     */
    void setVariable(String varName, Object value);

    /**
     * 取消对某个变量的设置
     * @param varName 变量名
     */
    void unsetVariable(String varName);

    /**
     * 取消所有已经设置过的变量
     */
    void unsetAllVariables();

    /**
     * 执行指定表达式语句
     * @param expr 表达式
     * @return 返回表达式执行的返回值
     */
    Object eval(String expr);

    /**
     * 执行指定返回值类型为boolean类型的表达式语句
     * @param expr 表达式
     * @param defValue 执行失败返回的默认值
     * @return 返回表达式执行返回的boolean值
     */
    boolean evalBoolean(String expr, boolean defValue);
}
