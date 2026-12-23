package com.rapid.framework.data.variant;

public final class BooleanVariant {
    private boolean value;

    public BooleanVariant() {
    }

    public BooleanVariant(boolean value) {
        this.value = value;
    }

    public boolean getValue() {
        return value;
    }

    public void setValue(boolean value) {
        this.value = value;
    }

    public boolean isTrue() {
        return value;
    }

    public boolean isFalse() {
        return !value;
    }

    public static BooleanVariant of(boolean value) {
        return new BooleanVariant(value);
    }
}
