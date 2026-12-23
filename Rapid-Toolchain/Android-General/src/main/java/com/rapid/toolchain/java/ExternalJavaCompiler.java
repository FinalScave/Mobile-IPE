package com.rapid.toolchain.java;

import android.content.Context;

import com.rapid.api.project.toolchain.java.JavaCompiler;
import com.rapid.api.project.toolchain.java.JavacParams;
import com.rapid.util.reflect.Reflect;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import dalvik.system.DexClassLoader;

/**
 * 使用Dex加载的外部Java编译器
 */
public class ExternalJavaCompiler extends DexClassLoader implements JavaCompiler {
    private final String compilerMainClass;
    private final String javaVersion;

    public ExternalJavaCompiler(Context context, String dexPath, String javaVersion, String compilerMainClass) {
        super(dexPath, context.getCodeCacheDir().getPath(), null, context.getClassLoader());
        this.javaVersion = javaVersion;
        this.compilerMainClass = compilerMainClass;
    }

    @Override
    public String getCompilerVersion() {
        return javaVersion;
    }

    @Override
    public boolean compile(JavacParams params, OnExecutionCallback callback) {
        String[] args = JavacCommandUtil.genCommands(params, javaVersion).toArray(new String[0]);
        JavacOutputLogger logger = new JavacOutputLogger(callback);
        Object result = Reflect.on(compilerMainClass, this).create("javac", new PrintWriter(logger, true))
                .call("compile", new Object[]{args}).get();
        try {
            logger.close();
        } catch (IOException ignore) {
        }
        return Reflect.on(result).call("isOK").get();
    }
}
