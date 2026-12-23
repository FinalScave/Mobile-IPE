package com.rapid.api.component.input;

import com.rapid.framework.data.convertion.ToStringConverter;

public class MultipleOptionRequest<T> implements InputRequest {
    private T[] items;
    private ToStringConverter<T> converter;

    public MultipleOptionRequest(T[] items, ToStringConverter<T> converter) {
        this.items = items;
        this.converter = converter;
    }

    @Override
    public int getKind() {
        return OPTION_SINGLE;
    }

    public T[] getItems() {
        return items;
    }
}
