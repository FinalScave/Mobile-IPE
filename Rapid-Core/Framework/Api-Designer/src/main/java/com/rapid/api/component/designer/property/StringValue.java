package com.rapid.api.component.designer.property;

public class StringValue extends ObjectValue<String> {

    public StringValue(Property property) {
        super(property);
    }

    public StringValue(Property property, String value) {
        super(property);
        this.value = value;
    }
}
