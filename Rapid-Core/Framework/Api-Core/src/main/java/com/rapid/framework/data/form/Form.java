package com.rapid.framework.data.form;

import java.util.LinkedList;
import java.util.List;

/**
 * 需求信息集合类
 * @author Scave
 */
public class Form {
    protected final List<FormInput> formInputs = new LinkedList<>();

    public void addInput(FormInput input) {
        if (input.getKey() == null) {
            throw new IllegalArgumentException("The key of FormInput can not be null!");
        }
        formInputs.add(input);
    }

    public FormInput getInput(String key) {
        for (FormInput formInput : formInputs) {
            if (key.equals(formInput.getKey())) {
                return formInput;
            }
        }
        return null;
    }

    public boolean hasInput(String key) {
        for (FormInput formInput : formInputs) {
            if (key.equals(formInput.getKey())) {
                return true;
            }
        }
        return false;
    }

    public List<FormInput> getInputs() {
        return formInputs;
    }
}
