package com.rapid.api.project.toolchain.android.d8;

import java.nio.file.Path;
import java.util.Collection;

public class D8CompileParams {
    public int minApiLevel = 21;
    public boolean debug;
    public boolean intermediate = false;
    public OutputKind outputKind = OutputKind.DexIndexed;
    public Path outputDir;
    public Collection<Path> classpathFiles;
    public Collection<Path> libraryFiles;
    public Collection<Path> programFiles;
    /**
     * 主dex强制包含的类名列表（不是文件，是类名）
     */
    public Collection<String> mainDexClasses;

    public enum OutputKind {
        DexIndexed,
        DexFilePerClassFile,
        DexFilePerClass,
        ClassFile
    }
}
