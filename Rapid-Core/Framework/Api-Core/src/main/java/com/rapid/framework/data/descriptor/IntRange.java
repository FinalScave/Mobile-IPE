package com.rapid.framework.data.descriptor;

public class IntRange {
    public int start = -1;
    public int end = -1;

    public IntRange() {
    }

    public IntRange(int start, int end) {
        this.start = start;
        this.end = end;
    }

    public static IntRange forLength(int start, int length) {
        return new IntRange(start, start + length);
    }
}
