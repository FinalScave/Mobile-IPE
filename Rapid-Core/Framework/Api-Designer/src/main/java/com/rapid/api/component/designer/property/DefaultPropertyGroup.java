package com.rapid.api.component.designer.property;

import java.util.List;

public class DefaultPropertyGroup implements PropertyGroup {
    private String category;
    private List<Property> items;

    public DefaultPropertyGroup(String category, List<Property> items) {
        this.category = category;
        this.items = items;
    }

    @Override
    public String getCategory() {
        return category;
    }

    @Override
    public int count() {
        return items.size();
    }

    @Override
    public Property at(int index) {
        return items.get(index);
    }

    @Override
    public List<Property> getProperties() {
        return items;
    }
}
