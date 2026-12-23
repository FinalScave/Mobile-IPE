package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;
import studio.java.base.lang.java.engine.rewrite.util.JavaType;

import java.io.File;
import java.util.Map;

import com.rapid.api.lang.engine.baseModel.TextEdit;

class AddParameter implements WorkspaceRewrite {
    final String className, methodName;
    final String[] erasedParameterTypes;
    final JavaType newParameterType;
    final int insertAfterParameter;

    AddParameter(
            String className,
            String methodName,
            String[] erasedParameterTypes,
            JavaType newParameterType,
            int insertAfterParameter) {
        this.className = className;
        this.methodName = methodName;
        this.erasedParameterTypes = erasedParameterTypes;
        this.newParameterType = newParameterType;
        this.insertAfterParameter = insertAfterParameter;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        return WorkspaceRewrite.CANCELLED;
    }
}
