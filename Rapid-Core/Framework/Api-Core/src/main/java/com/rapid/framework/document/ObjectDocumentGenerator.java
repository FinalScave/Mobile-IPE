package com.rapid.framework.document;

public abstract class ObjectDocumentGenerator<T> implements DocumentGenerator<T> {
    @Override
    public final String generate(T source, DocumentKind kind, Locale locale) {
        if (kind == DocumentKind.HTML) {
            return generateHtml(source, locale);
        } else if (kind == DocumentKind.MARKDOWN) {
            return generateMarkdown(source, locale);
        } else {
            return generateText(source, locale);
        }
    }

    public abstract String generateText(T source, Locale locale);
    public abstract String generateMarkdown(T source, Locale locale);
    public abstract String generateHtml(T source, Locale locale);
}
