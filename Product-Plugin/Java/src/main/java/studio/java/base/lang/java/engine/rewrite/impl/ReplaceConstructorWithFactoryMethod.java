package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;

import java.io.File;
import java.util.Map;

import com.rapid.api.lang.engine.baseModel.TextEdit;

class ReplaceConstructorWithFactoryMethod implements WorkspaceRewrite {
    final String className;
    final String[] erasedParameterTypes;
    final String factoryMethodName;

    ReplaceConstructorWithFactoryMethod(String className, String[] erasedParameterTypes, String factoryMethodName) {
        this.className = className;
        this.erasedParameterTypes = erasedParameterTypes;
        this.factoryMethodName = factoryMethodName;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        return CANCELLED;
    }
}
