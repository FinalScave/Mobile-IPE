package com.rapid.api.component.designer.property;

import android.graphics.drawable.Drawable;

public class DefaultProperty implements Property {
    private String name;
    private String description;
    private Drawable icon;

    public DefaultProperty(String name, String description, Drawable icon) {
        this.name = name;
        this.description = description;
        this.icon = icon;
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
    public <T> Value<T> makeValue(T value) {
        return new ObjectValue<>(this, value);
    }

    @Override
    public StringValue makeValue(String value) {
        return new StringValue(this, value);
    }

    @Override
    public IntValue makeValue(int value) {
        return new IntValue(this, value);
    }

    @Override
    public FloatValue makeValue(float value) {
        return new FloatValue(this, value);
    }
}
