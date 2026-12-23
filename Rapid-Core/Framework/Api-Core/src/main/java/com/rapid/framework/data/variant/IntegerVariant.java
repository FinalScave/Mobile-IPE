package com.rapid.framework.data.variant;

public final class IntegerVariant {
    private int value = 0;

    public void increase() {
        value++;
    }

    public void decrease() {
        value--;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}