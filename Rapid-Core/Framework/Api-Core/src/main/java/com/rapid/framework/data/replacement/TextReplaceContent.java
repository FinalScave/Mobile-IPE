package com.rapid.framework.data.replacement;

public class TextReplaceContent implements ReplaceContent{
    private String target;
    private String replacement;

    public TextReplaceContent(String target, String replacement) {
        this.target = target;
        this.replacement = replacement;
    }

    @Override
    public String getTarget() {
        return target;
    }

    @Override
    public String getReplacement() {
        return replacement;
    }
}
