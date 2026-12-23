package com.rapid.framework.program.js;

import java.io.File;

/**
 * Created by Scave on 2024/10/23
 */
public interface JSRuntime {
    /**
     * 注入内置环境
     */
    void loadBuiltinEnv();

    /**
     * 注入一个Java对象
     * @param name 名称
     * @param javaObject 对象实例
     */
    void setJavaObject(String name, Object javaObject);

    /**
     * 执行JS代码文件
     * @param file JS文件
     * @return 返回值对象
     */
    Object runScriptFile(File file) throws Exception;

    /**
     * 执行JS代码
     * @param code 代码
     * @return 返回值对象
     */
    Object runScript(String code) throws Exception;

    /**
     * 执行JS代码中某个函数，必须在runScript之后调用
     */
    Object callFunction(String functionName, Object... params) throws Exception;

    /**
     * 获取某个变量的值
     * @param variableName 变量名
     * @return 变量值
     */
    Object getVariable(String variableName);

    /**
     * 清空JS环境
     */
    void reset();
}
