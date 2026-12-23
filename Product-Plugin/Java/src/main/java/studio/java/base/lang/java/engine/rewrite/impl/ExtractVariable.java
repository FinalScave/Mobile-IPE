package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;
import studio.java.base.lang.java.engine.rewrite.util.JavaType;

import java.io.File;
import java.util.Map;

import com.rapid.api.lang.engine.baseModel.TextEdit;

class ExtractVariable implements WorkspaceRewrite {
    final String className;
    final JavaType type;
    final int startPosition, endPosition;

    ExtractVariable(String className, JavaType type, int startPosition, int endPosition) {
        this.className = className;
        this.type = type;
        this.startPosition = startPosition;
        this.endPosition = endPosition;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        return WorkspaceRewrite.CANCELLED;
    }
}
