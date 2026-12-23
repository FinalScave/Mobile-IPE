package com.rapid.toolchain.java;

import com.rapid.api.project.toolchain.java.JavaCompiler;
import com.rapid.api.project.toolchain.java.JavacParams;

import java.util.List;

public abstract class BaseJavaCompiler implements JavaCompiler {
    public List<String> toJavacArgs(JavacParams params) {
        return JavacCommandUtil.genCommands(params, getCompilerVersion());
    }
}
