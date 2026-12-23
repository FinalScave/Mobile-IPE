package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;

import java.io.File;
import java.util.Map;

import com.rapid.api.lang.engine.baseModel.TextEdit;

class InlineField implements WorkspaceRewrite {
    final String className, fieldName;

    InlineField(String className, String fieldName) {
        this.className = className;
        this.fieldName = fieldName;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        return WorkspaceRewrite.CANCELLED;
    }
}
