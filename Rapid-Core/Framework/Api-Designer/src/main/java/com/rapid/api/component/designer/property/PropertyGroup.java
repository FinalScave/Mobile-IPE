package com.rapid.api.component.designer.property;

import java.util.List;

public interface PropertyGroup {
    String getCategory();

    int count();

    Property at(int index);

    List<Property> getProperties();
}
