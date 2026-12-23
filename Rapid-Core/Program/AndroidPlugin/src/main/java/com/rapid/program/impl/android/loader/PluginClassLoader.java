package com.rapid.program.impl.android.loader;

import com.rapid.framework.program.android.DvmPluginClassLoader;
import com.rapid.framework.program.android.DvmPluginWrapper;

import dalvik.system.DexClassLoader;

/**
 * Android插件DEX类加载器
 * @author Scave
 */
public class PluginClassLoader extends DexClassLoader implements DvmPluginClassLoader {

    private final DvmPluginWrapper wrapper;

    public PluginClassLoader(
            DvmPluginWrapper wrapper,
            String dexPath,
            String optimizedDirectory,
            String libraryPath,
            ClassLoader parent
    ) {
        super(dexPath, optimizedDirectory, libraryPath, parent);
        this.wrapper = wrapper;
    }

    @Override
    public DvmPluginWrapper getPluginWrapper() {
        return wrapper;
    }
}
