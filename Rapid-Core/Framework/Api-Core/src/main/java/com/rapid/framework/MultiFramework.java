package com.rapid.framework;

/**
 * 具有多个子框架的单元框架
 */
public interface MultiFramework<F extends Framework> extends Framework {

    /**
     * 设置当前活跃的子框架
     */
    void setActive(F framework);

    /**
     * 获取当前活跃的子框架
     */
    F getActive();

    /**
     * 获取指定标识符的子框架
     * @param identifier 标识符
     * @return 子框架
     */
    F getFramework(String identifier);

    /**
     * 获取所有子框架
     */
    Iterable<F> getFrameworks();
}
