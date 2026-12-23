package com.rapid.api.component.designer.property;

public class IntValue extends ObjectValue<Integer> {
    public IntValue(Property property) {
        super(property);
    }

    public IntValue(Property property, int value) {
        super(property, value);
    }
}
