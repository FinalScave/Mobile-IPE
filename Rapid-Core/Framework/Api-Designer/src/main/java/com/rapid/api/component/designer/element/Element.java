package com.rapid.api.component.designer.element;

import com.rapid.api.component.designer.property.Property;
import com.rapid.api.component.designer.property.Value;

import java.util.List;

/**
 * 布局组件接口
 */
public interface Element {
    ElementClass getElementClass();

    /**
     * 是否为根节点
     */
    boolean isRoot();

    void setParent(Element element);

    Element getParent();

    List<Element> getChildren();

    void addChild(Element element);

    void accept(Visitor visitor);

    /**
     * 计算下含所有结点数量
     */
    int countNode();

    /**
     * 计算到最后一个孩子节点中间包含的所有结点数量
     */
    int countToLastChild();

    String getDisplayInfo();

    void setProperty(Property property, Value<?> value);

    Value<?> getProperty(Property property);

    interface Visitor {
        void visitElement(Element element);
    }
}
