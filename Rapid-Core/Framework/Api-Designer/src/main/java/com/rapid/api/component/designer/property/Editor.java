package com.rapid.api.component.designer.property;

import com.rapid.api.component.designer.element.Element;

public interface Editor {
    void editProperty(Element element, Property property, Callback callback);

    public interface Callback {
        void updateProperty(Property property, Value<?> value);
    }
}
