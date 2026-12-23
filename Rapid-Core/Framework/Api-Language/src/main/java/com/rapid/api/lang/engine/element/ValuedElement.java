package com.rapid.api.lang.engine.element;

/**
 * Literal Value
 */
public interface ValuedElement extends Element {
    Object getValue();

    int getValueKind();

    interface ValueKind {
        int STRING = 0;
        int INTEGER = 1;
        int LONG = 2;
        int BOOLEAN = 3;
        int DOUBLE = 4;
        int FLOAT = 5;
        int CHAR = 6;
        int NULL = 7;
    }
}
