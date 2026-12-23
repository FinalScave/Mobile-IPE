package com.rapid.api.lang.engine;

public abstract class AbstractProvider<C extends LanguageContext> {
    protected final C context;

    public AbstractProvider(C context) {
        this.context = context;
    }
}
