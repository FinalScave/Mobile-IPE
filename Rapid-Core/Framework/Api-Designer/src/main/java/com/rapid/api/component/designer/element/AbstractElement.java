package com.rapid.api.component.designer.element;

import android.util.ArrayMap;

import com.rapid.api.component.designer.property.Property;
import com.rapid.api.component.designer.property.Value;
import com.rapid.framework.data.variant.IntegerVariant;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class AbstractElement implements Element {
    protected ElementClass elementClass;
    protected Element parent;
    protected List<Element> children;
    protected Map<Property, Value<?>> properties = new ArrayMap<>();

    public AbstractElement(ElementClass elementClass) {
        this.elementClass = elementClass;
    }

    @Override
    public ElementClass getElementClass() {
        return elementClass;
    }

    @Override
    public boolean isRoot() {
        return parent == null;
    }

    @Override
    public void setParent(Element parent) {
        this.parent = parent;
    }

    @Override
    public Element getParent() {
        return parent;
    }

    @Override
    public List<Element> getChildren() {
        return children;
    }

    @Override
    public void addChild(Element element) {
        if (children == null) {
            children = new ArrayList<>();
        }
        children.add(element);
        element.setParent(this);
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visitElement(this);
        scan(children, visitor);
    }

    @Override
    public int countNode() {
        IntegerVariant count = new IntegerVariant();
        scan(children, node -> count.increase());
        return count.getValue();
    }

    @Override
    public int countToLastChild() {
        if (children == null || children.isEmpty()) {
            return 0;
        }
        IntegerVariant count = new IntegerVariant();
        try {
            scan(children, element -> {
                count.increase();
                if (element == children.get(children.size() - 1)) {
                    throw new RuntimeException();
                }
            });
        } catch (RuntimeException ignore) {
        }
        return count.getValue();
    }

    @Override
    public void setProperty(Property property, Value<?> value) {
        properties.put(property, value);
    }

    @Override
    public Value<?> getProperty(Property property) {
        return properties.get(property);
    }

    private void scan(Element element, Visitor visitor) {
        if (element != null) {
            element.accept(visitor);
        }
    }

    private void scan(List<Element> elements, Visitor visitor) {
        if (elements == null) {
            return;
        }
        for (Element element : elements) {
            scan(element, visitor);
        }
    }
}
