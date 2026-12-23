package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;
import studio.java.base.lang.java.engine.rewrite.util.JavaType;

import java.io.File;
import java.util.Map;

import com.rapid.api.lang.engine.baseModel.TextEdit;

class ExtractMethod implements WorkspaceRewrite {
    final String className, methodName;
    final String[] parameterNames;
    final JavaType[] parameterTypes;
    final JavaType returnType;
    final int startPosition, endPosition;

    ExtractMethod(
            String className,
            String methodName,
            String[] parameterNames,
            JavaType[] parameterTypes,
            JavaType returnType,
            int startPosition,
            int endPosition) {
        this.className = className;
        this.methodName = methodName;
        this.parameterNames = parameterNames;
        this.parameterTypes = parameterTypes;
        this.returnType = returnType;
        this.startPosition = startPosition;
        this.endPosition = endPosition;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        return WorkspaceRewrite.CANCELLED;
    }
}
