package com.rapid.framework;

/**
 * 树形结构的单元框架
 *
 * @param <P> 父单元框架的类型
 * @param <C> 子单元框架的类型
 * @author Scave
 */
public interface TreeFramework<P extends Framework, C extends Framework> extends Framework {

    /**
     * 获取父单元框架
     */
    P getParent();

    /**
     * 获取所有子框架
     */
    Iterable<C> getFrameworks();

    /**
     * 设置当前活跃的子框架
     */
    void setActive(C framework);

    /**
     * 获取当前活跃的子框架
     */
    C getActive();

    /**
     * 获取指定标识符的子框架
     *
     * @param identifier 标识符
     * @return 子框架
     */
    C getFramework(String identifier);
}
