package com.rapid.api.lang.engine.action;

import com.rapid.api.lang.engine.lint.Diagnostic;

import java.util.List;

public class CodeActionContext {
    public List<Diagnostic> diagnostics;

    public CodeActionContext() {
    }

    public CodeActionContext(List<Diagnostic> diagnostics) {
        this.diagnostics = diagnostics;
    }
}
