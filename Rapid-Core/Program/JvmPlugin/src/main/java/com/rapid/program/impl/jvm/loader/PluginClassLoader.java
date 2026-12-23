package com.rapid.program.impl.jvm.loader;

import com.rapid.framework.program.jvm.JvmPluginClassLoader;
import com.rapid.framework.program.jvm.JvmPluginWrapper;

import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * JVM插件jar加载器
 * @author Scave
 */
public class PluginClassLoader extends URLClassLoader implements JvmPluginClassLoader {

    private final JvmPluginWrapper wrapper;

    public PluginClassLoader(
            JvmPluginWrapper wrapper,
            URL jarUrl,
            ClassLoader parent
    ) throws MalformedURLException {
        this(wrapper, new URL[] {jarUrl}, parent);
    }

    public PluginClassLoader(
            JvmPluginWrapper wrapper,
            URL[] jarUrls,
            ClassLoader parent
    ) throws MalformedURLException {
        super(jarUrls, parent);
        this.wrapper = wrapper;
    }

    @Override
    public JvmPluginWrapper getPluginWrapper() {
        return wrapper;
    }
}
