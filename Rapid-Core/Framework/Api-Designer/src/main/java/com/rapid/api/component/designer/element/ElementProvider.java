package com.rapid.api.component.designer.element;

import java.util.List;

public interface ElementProvider {
    List<ElementClassGroup> getElementClassGroups();

    Element addElement(Element parent, ElementClass elementClass);
}
