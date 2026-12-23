package com.rapid.program.impl.jvm.wrapper;

import com.rapid.framework.program.jvm.PluginDescriptor;

import java.io.File;

public abstract class BasePluginDescriptor implements PluginDescriptor {
    private transient ClassLoader classLoader;
    private transient File pluginDir;
    private transient File libraryDir;

    @Override
    public ClassLoader getClassLoader() {
        return classLoader;
    }

    public void setClassLoader(ClassLoader classLoader) {
        this.classLoader = classLoader;
    }

    @Override
    public File getLibraryDir() {
        return libraryDir;
    }

    public void setLibraryDir(File libraryDir) {
        this.libraryDir = libraryDir;
    }

    @Override
    public File getProgramDir() {
        return pluginDir;
    }

    public void setPluginDir(File pluginDir) {
        this.pluginDir = pluginDir;
    }
}
