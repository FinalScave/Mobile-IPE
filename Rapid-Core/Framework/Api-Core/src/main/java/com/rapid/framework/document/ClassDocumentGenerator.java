package com.rapid.framework.document;

public abstract class ClassDocumentGenerator<T> implements DocumentGenerator<Class<? extends T>> {
    @Override
    public final String generate(Class<? extends T> source, DocumentKind kind, Locale locale) {
        if (kind == DocumentKind.HTML) {
            return generateHtml(source, locale);
        } else if (kind == DocumentKind.MARKDOWN) {
            return generateMarkdown(source, locale);
        } else {
            return generateText(source, locale);
        }
    }

    public abstract String generateText(Class<? extends T> source, Locale locale);
    public abstract String generateMarkdown(Class<? extends T> source, Locale locale);
    public abstract String generateHtml(Class<? extends T> source, Locale locale);
}
