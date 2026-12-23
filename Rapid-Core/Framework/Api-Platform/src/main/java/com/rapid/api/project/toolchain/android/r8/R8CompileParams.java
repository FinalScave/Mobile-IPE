package com.rapid.api.project.toolchain.android.r8;

import java.nio.file.Path;
import java.util.Collection;

public class R8CompileParams {
    public int minApiLevel = 21;
    public boolean debug;
    public OutputKind outputKind = OutputKind.DexIndexed;
    public Path outputDir;
    public Collection<Path> classpathFiles;
    public Collection<Path> libraryFiles;
    public Collection<Path> programFiles;
    /**
     * 主dex强制包含的类名列表（不是文件，是类名）
     */
    public Collection<String> mainDexClasses;
    /**
     * 混淆规则文件
     */
    public Collection<Path> proguardConfigFiles;
    /**
     * mapping输出文件
     */
    public Path mappingOutputFile;

    public enum OutputKind {
        DexIndexed,
        DexFilePerClassFile,
        DexFilePerClass,
        ClassFile
    }
}
