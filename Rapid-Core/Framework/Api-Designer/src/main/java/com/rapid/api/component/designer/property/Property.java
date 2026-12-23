package com.rapid.api.component.designer.property;

import android.graphics.drawable.Drawable;

public interface Property {
    String getName();

    String getDescription();

    Drawable getIcon();

    <T> Value<T> makeValue(T value);

    StringValue makeValue(String value);

    IntValue makeValue(int value);

    FloatValue makeValue(float value);

    @Override
    int hashCode();
}
