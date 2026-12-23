package com.rapid.api.component.input;

public class TextRequest implements InputRequest {
    private String placeholder;
    private String defaultText;
    private boolean textSelected;

    public TextRequest(String placeholder) {
        this.placeholder = placeholder;
    }

    public TextRequest(String placeholder, String defaultText, boolean textSelected) {
        this.placeholder = placeholder;
        this.defaultText = defaultText;
        this.textSelected = textSelected;
    }

    @Override
    public int getKind() {
        return TEXT;
    }

    public String getPlaceholder() {
        return placeholder;
    }

    public String getDefaultText() {
        return defaultText;
    }

    public boolean isTextSelected() {
        return textSelected;
    }
}
