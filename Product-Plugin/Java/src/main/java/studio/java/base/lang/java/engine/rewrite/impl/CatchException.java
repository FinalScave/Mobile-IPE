package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;

import java.io.File;
import java.util.Map;

import com.rapid.api.lang.engine.baseModel.TextEdit;

class CatchException implements WorkspaceRewrite {
    final String className;
    final String exceptionType;
    final int position;

    CatchException(String className, String exceptionType, int position) {
        this.className = className;
        this.exceptionType = exceptionType;
        this.position = position;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        return CANCELLED;
    }
}
