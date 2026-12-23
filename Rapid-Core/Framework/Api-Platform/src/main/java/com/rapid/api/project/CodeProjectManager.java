package com.rapid.api.project;

import com.rapid.api.project.service.DefaultLanguageManager;
import com.rapid.api.project.service.LanguageManager;

public abstract class CodeProjectManager<T extends Project>
        extends BaseProjectManager<T> {

    protected LanguageManager languageManager;

    public CodeProjectManager() {
        super();
        this.languageManager = new DefaultLanguageManager();
        addService(LanguageManager.class, languageManager);
    }

    public LanguageManager getLanguageManager() {
        return languageManager;
    }
}
