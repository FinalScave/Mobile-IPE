package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;

import java.io.File;
import java.util.Map;

import com.rapid.api.lang.engine.baseModel.TextEdit;

public class ChangeMethodAccess implements WorkspaceRewrite {
    final String className, methodName;
    final String[] erasedParameterTypes;
    /** 0 = private; 1 = package-private; 2 = protected; 3 = public */
    final int newAccess;

    public ChangeMethodAccess(String className, String methodName, String[] erasedParameterTypes, int newAccess) {
        this.className = className;
        this.methodName = methodName;
        this.erasedParameterTypes = erasedParameterTypes;
        this.newAccess = newAccess;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        return CANCELLED;
    }
}
