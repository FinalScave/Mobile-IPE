package com.rapid.framework.data.form;

public class OptionFormInput extends FormInput {
    private FormInput[] options;
    private FormInput userOption;

    public OptionFormInput(String key, String name, String description, FormInput[] options) {
        super(key, name, description);
        this.options = options;
        this.kind = Kind.OPTIONS;
    }

    @Override
    public Object getValue() {
        return userOption.getValue();
    }

    public FormInput[] getOptions() {
        return options;
    }

    public FormInput getUserOption() {
        return userOption;
    }

    public void setUserOption(FormInput input) {
        this.userOption = input;
    }
}
