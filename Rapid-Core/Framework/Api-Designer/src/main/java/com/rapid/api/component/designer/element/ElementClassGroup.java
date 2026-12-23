package com.rapid.api.component.designer.element;

import java.util.List;

public interface ElementClassGroup {
    String getCategory();

    int count();

    ElementClass at(int index);

    List<ElementClass> getElementClasses();
}
