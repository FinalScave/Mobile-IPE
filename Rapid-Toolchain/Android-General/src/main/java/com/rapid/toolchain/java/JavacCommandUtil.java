package com.rapid.toolchain.java;

import com.rapid.api.project.toolchain.java.JavacParams;
import com.rapid.util.text.StringJoiner;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class JavacCommandUtil {
    public static List<String> genCommands(JavacParams params, String compilerVersion) {
        boolean isJava9OrHigher = Double.parseDouble(compilerVersion) > 1.8;
        List<String> javacCommands = new ArrayList<>();
        if (isJava9OrHigher) {
            javacCommands.add("-classpath");
            StringJoiner joiner = new StringJoiner(File.pathSeparator);
            if (params.bootClassPaths != null) {
                for (String bootClassPath : params.bootClassPaths) {
                    joiner.add(bootClassPath);
                }
            }
            if (params.classPaths != null) {
                for (String classPath : params.classPaths) {
                    joiner.add(classPath);
                }
            }
            javacCommands.add(joiner.toString());
        } else {
            if (params.bootClassPaths != null) {
                javacCommands.add("-bootclasspath");
                StringJoiner joiner = new StringJoiner(File.pathSeparator);
                for (String bootClassPath : params.bootClassPaths) {
                    joiner.add(bootClassPath);
                }
                javacCommands.add(joiner.toString());
            }
            if (params.classPaths != null) {
                javacCommands.add("-classpath");
                StringJoiner joiner = new StringJoiner(File.pathSeparator);
                for (String classPath : params.classPaths) {
                    joiner.add(classPath);
                }
                javacCommands.add(joiner.toString());
            }
        }
        if (params.sourceVersion != null) {
            javacCommands.add("-source");
            javacCommands.add(params.sourceVersion);
        }
        if (params.targetVersion != null) {
            javacCommands.add("-target");
            javacCommands.add(params.targetVersion);
        }
        javacCommands.add("-d");
        javacCommands.add(params.outputPath);
        if (params.options != null) {
            Collections.addAll(javacCommands, params.options);
        }
        javacCommands.addAll(params.inputJavaFiles);
        return javacCommands;
    }
}
