package com.rapid.toolchain.java;

import com.rapid.api.project.toolchain.java.JavacParams;

import org.eclipse.jdt.core.compiler.batch.BatchCompiler;

import java.io.PrintWriter;

public class ECJ8Compiler extends BaseJavaCompiler {
    @Override
    public String getCompilerVersion() {
        return "1.8";
    }

    @Override
    public boolean compile(JavacParams params, OnExecutionCallback callback) {
        String[] args = toJavacArgs(params).toArray(new String[0]);
        JavacOutputLogger logger = new JavacOutputLogger(callback);
        PrintWriter printWriter = new PrintWriter(logger);
        return BatchCompiler.compile(args, printWriter, printWriter, null);
    }
}
