package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;

import java.io.File;
import java.util.Map;

import com.rapid.api.lang.engine.baseModel.TextEdit;

class InlineVariable implements WorkspaceRewrite {
    final String className;
    final int position;

    InlineVariable(String className, int position) {
        this.className = className;
        this.position = position;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        return WorkspaceRewrite.CANCELLED;
    }
}
