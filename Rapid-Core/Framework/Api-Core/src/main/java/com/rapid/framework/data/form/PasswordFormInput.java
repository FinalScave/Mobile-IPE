package com.rapid.framework.data.form;

public class PasswordFormInput extends FormInput {

    public PasswordFormInput(String key, String name, String description) {
        super(key, name, description);
    }

    public PasswordFormInput(Kind kind, String key, String name, String description) {
        super(kind, key, name, description);
    }

    public PasswordFormInput(Kind kind, String key, String name, String description, Object value) {
        super(kind, key, name, description, value);
    }
}
