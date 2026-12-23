package com.rapid.api.component.designer.element;

import android.graphics.drawable.Drawable;

import com.rapid.api.component.designer.property.PropertyGroup;

import java.util.List;

public interface ElementClass {
    String getName();

    String getDescription();

    Drawable getIcon();

    List<PropertyGroup> getEditablePropertyGroups();
}
