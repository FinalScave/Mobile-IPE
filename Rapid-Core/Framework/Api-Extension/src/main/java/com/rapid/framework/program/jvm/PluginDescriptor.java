package com.rapid.framework.program.jvm;

import com.rapid.framework.program.ProgramDescriptor;

import java.io.File;

/**
 * 插件描述符接口
 * @author Scave
 */
public interface PluginDescriptor extends ProgramDescriptor {
    /**
     * 获取动态库加载目录
     * @return 动态库加载目录
     */
    File getLibraryDir();

    /**
     * 插件的ClassLoader
     * @return ClassLoader实例
     */
    ClassLoader getClassLoader();
}
