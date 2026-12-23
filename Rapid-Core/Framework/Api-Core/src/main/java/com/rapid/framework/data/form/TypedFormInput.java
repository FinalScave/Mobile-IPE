package com.rapid.framework.data.form;

import android.text.InputType;

public class TypedFormInput extends FormInput {
    public int inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_NORMAL;

    public TypedFormInput(int inputType, Kind kind, String key, String name, String description) {
        super(kind, key, name, description);
        setInputType(inputType);
    }

    public TypedFormInput(int inputType, Kind kind, String key, String name, String description, Object value) {
        super(kind, key, name, description, value);
        setInputType(inputType);
    }

    public int getInputType() {
        return inputType;
    }

    public void setInputType(int inputType) {
        this.inputType = inputType;
    }
}
