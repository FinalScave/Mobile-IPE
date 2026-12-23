package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;

import java.io.File;
import java.util.Map;

import com.rapid.api.lang.engine.baseModel.TextEdit;

class RemoveParameter implements WorkspaceRewrite {
    final String className, methodName;
    final String[] erasedParameterTypes;
    final int parameterToRemove;

    RemoveParameter(String className, String methodName, String[] erasedParameterTypes, int parameterToRemove) {
        this.className = className;
        this.methodName = methodName;
        this.erasedParameterTypes = erasedParameterTypes;
        this.parameterToRemove = parameterToRemove;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        return WorkspaceRewrite.CANCELLED;
    }
}
