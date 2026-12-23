package com.rapid.api.ext.plugin;

import com.rapid.api.ext.program.Programs;
import com.rapid.framework.program.ProgramDescriptor;
import com.rapid.framework.program.ProgramManager;
import com.rapid.framework.program.jvm.IPluginClassLoader;
import com.rapid.framework.program.jvm.Plugin;
import com.rapid.framework.program.jvm.PluginDescriptor;
import com.rapid.framework.program.wrapper.ProgramWrapper;
import com.rapid.program.impl.manager.ProgramManagerImpl;

import java.io.File;

/**
 * Java插件环境工具类
 *
 * @author Scave
 */
public class JavaPlugins extends Programs {

    public static boolean hasAnyPlugin() {
        ProgramManager programManager = ProgramManagerImpl.getInstance();
        return programManager.hasAnyProgram();
    }

    /**
     * 判断是否有指定插件
     *
     * @param packageName 插件包名
     */
    public static boolean hasPlugin(String packageName) {
        ProgramManager programManager = ProgramManagerImpl.getInstance();
        return programManager.findProgram(packageName) instanceof Plugin;
    }

    /**
     * 通过插件类对象获取插件目录
     *
     * @param obj 插件类对象
     * @return Context实例
     */
    public static File getPluginDir(Object obj) {
        if (obj == null) {
            return null;
        }
        return getPluginDir(obj.getClass());
    }

    /**
     * 通过插件类对象获取插件目录
     *
     * @return Context实例
     */
    public static File getPluginDir(Class<?> clazz) {
        ClassLoader classLoader = clazz.getClassLoader();
        if (classLoader instanceof IPluginClassLoader) {
            return ((IPluginClassLoader) classLoader).getPluginWrapper().getDescriptor().getProgramDir();
        } else {
            return null;
        }
    }

    /**
     * 通过插件包名获取指定插件的ClassLoader
     *
     * @param id 插件ID
     * @return 对应插件ClassLoader实例
     */
    public static ClassLoader getPluginLoader(String id) {
        ProgramManager programManager = ProgramManagerImpl.getInstance();
        ProgramWrapper<?, ?, ?> programWrapper = programManager.findProgramWrapper(id);
        if (programWrapper == null) {
            return null;
        }
        ProgramDescriptor descriptor = programWrapper.getDescriptor();
        if (descriptor instanceof PluginDescriptor) {
            return ((PluginDescriptor) descriptor).getClassLoader();
        }
        return ClassLoader.getSystemClassLoader();
    }
}
