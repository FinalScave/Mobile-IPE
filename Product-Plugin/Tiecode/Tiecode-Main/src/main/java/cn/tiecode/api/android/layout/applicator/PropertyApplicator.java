package cn.tiecode.api.android.layout.applicator;

import cn.tiecode.compiler.ide.tly.TLYProperty;

/**
 * 属性设置器
 * @author Scave
 */
public interface PropertyApplicator {
    /**
     * 设置属性
     * @param component 组件
     * @param property 属性
     */
    void apply(Object component, TLYProperty property);

    /**
     * 设置父布局所提供属性
     * @param parent 父布局组件
     * @param component 组件
     * @param property 属性
     */
    void applyParent(Object parent, Object component, Class<?> componentClass, TLYProperty property);
}
