package com.rapid.api.component.designer.element;

import android.graphics.drawable.Drawable;

import com.rapid.api.component.designer.property.PropertyGroup;

import java.util.List;

public class DefaultElementClass implements ElementClass {
    private String name;
    private String description;
    private Drawable icon;
    private List<PropertyGroup> propertyGroups;

    public DefaultElementClass(String name, String description, Drawable icon, List<PropertyGroup> propertyGroups) {
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.propertyGroups = propertyGroups;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public Drawable getIcon() {
        return icon;
    }

    @Override
    public List<PropertyGroup> getEditablePropertyGroups() {
        return propertyGroups;
    }
}
