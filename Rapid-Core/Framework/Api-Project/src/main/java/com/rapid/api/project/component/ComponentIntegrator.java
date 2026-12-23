package com.rapid.api.project.component;

import com.rapid.framework.Disposable;
import com.rapid.util.function.Consumer;

/**
 * 组件集成器，与Manager不同的是，integrator更偏于向某个对象中集成组件
 */
public interface ComponentIntegrator extends Disposable {
    /**
     * 通过名称获取组件
     * @param componentName 组件名称
     */
    Component getComponent(String componentName);

    /**
     * 通过类型获取组件
     * @param componentClass 组件类型
     */
    <T extends Component> T getComponent(Class<T> componentClass);

    /**
     * 接收一个指定类型的组件
     * @param componentClass 组件类型
     * @param consumer 回调函数
     */
    <T extends Component> void withComponent(Class<T> componentClass, Consumer<T> consumer);

    /**
     * 添加一个组件
     * @param component 组件实例
     */
    void addComponent(Component component);

    /**
     * 判断是否存在指定名称的组件
     * @param componentName 组件名称
     */
    boolean hasComponent(String componentName);

    /**
     * 判断是否存在指定类型的组件
     * @param componentClass 组件类型
     */
    <T extends Component> boolean hasComponent(Class<T> componentClass);

    /**
     * 列出所有Component
     */
    Iterable<Component> getComponents();
}
