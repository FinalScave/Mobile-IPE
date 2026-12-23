package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;
import studio.java.base.lang.java.engine.rewrite.util.JavaType;

import java.io.File;
import java.util.Map;

import com.rapid.api.lang.engine.baseModel.TextEdit;

class ExtractConstant implements WorkspaceRewrite {
    final String className, fieldName;
    final JavaType type;
    final int startPosition, endPosition;

    ExtractConstant(String className, String fieldName, JavaType type, int startPosition, int endPosition) {
        this.className = className;
        this.fieldName = fieldName;
        this.type = type;
        this.startPosition = startPosition;
        this.endPosition = endPosition;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        return WorkspaceRewrite.CANCELLED;
    }
}
