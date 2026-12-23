package com.rapid.framework.data.form;

public class FormInput {

    public Kind kind = Kind.STRING;
    public boolean large = false;
    public String key;
    public String name = "";
    public String description = "";
    public Object value;
    private Validator validator;

    public FormInput(String key, String name, String description) {
        this.key = key;
        this.name = name;
        this.description = description;
    }

    public FormInput(Kind kind, String key, String name, String description) {
        this.kind = kind;
        this.key = key;
        this.name = name;
        this.description = description;
    }

    public FormInput(Kind kind, String key, String name, String description, Object value) {
        this.kind = kind;
        this.key = key;
        this.name = name;
        this.description = description;
        this.value = value;
    }

    public String getKey() {
        return key;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Object getValue() {
        return value;
    }

    public String getStringValue() {
        return (String) value;
    }

    public int getIntValue() {
        return (int) value;
    }

    public boolean getBooleanValue() {
        return (boolean) value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    public boolean isLarge() {
        return large;
    }

    public Kind getKind() {
        return kind;
    }

    public void setValidator(Validator validator) {
        this.validator = validator;
    }

    public Validator getValidator() {
        return validator;
    }

    public interface Validator {
        /**
         * 验证输入是否合法，如果不合法请返回错误信息，否则返回null
         * @param input 当前验证输入项
         */
        String validate(FormInput input);
    }

    public enum Kind {
        /**
         * 文本类型
         */
        STRING,
        /**
         * 整数类型
         */
        INTEGER,
        /**
         * 布尔类型
         */
        BOOLEAN,
        /**
         * 选择类型
         */
        OPTIONS;
    }
}
