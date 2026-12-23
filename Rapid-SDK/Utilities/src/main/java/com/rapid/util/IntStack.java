package com.rapid.util;

public final class IntStack {
    private int[] values;
    private int size;

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int push(int value) {
        ensureCapacity(size + 1);
        values[size++] = value;
        return value;
    }

    public int peek() {
        return values == null ? 0 : values[size - 1];
    }

    public int pop() {
        ensureCapacity(size - 1);
        return values[--size];
    }

    public int get(int index) {
        return values == null ? 0 : values[index];
    }

    public void clear() {
        values = null;
        size = 0;
    }

    private void ensureCapacity(int size) {
        int len;
        if (values == null)
            values = new int[10];
        else if (size >= (len = values.length)) {
            int[] newValues = new int[size + (size >> 1)];
            System.arraycopy(values, 0, newValues, 0, len);
            values = newValues;
        }
        else if (size <= (len = (values.length >> 1))) {
            int[] newValues = new int[len];
            System.arraycopy(values, 0, newValues, 0, len);
            values = newValues;
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < size; ) {
            sb.append(values[i]);
            if (++i < size) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }

}