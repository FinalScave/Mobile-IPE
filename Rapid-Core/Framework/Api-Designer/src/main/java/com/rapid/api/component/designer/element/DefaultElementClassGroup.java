package com.rapid.api.component.designer.element;

import java.util.List;

public class DefaultElementClassGroup implements ElementClassGroup {
    private String category;
    private List<ElementClass> items;

    public DefaultElementClassGroup(String category, List<ElementClass> items) {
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
    public ElementClass at(int index) {
        return items.get(index);
    }

    @Override
    public List<ElementClass> getElementClasses() {
        return items;
    }
}
