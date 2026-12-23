package com.rapid.program.impl.jvm.wrapper;

import com.rapid.framework.annotation.Internal;
import com.rapid.program.impl.jvm.loader.PluginClassLoader;
import com.rapid.framework.program.jvm.JvmPlugin;
import com.rapid.framework.program.jvm.JvmPluginWrapper;
import com.rapid.framework.program.jvm.PluginDescriptor;
import com.rapid.framework.program.jvm.app.DefaultJavaPlugin;
import com.rapid.framework.program.jvm.app.JavaPlugin;
import com.rapid.framework.program.jvm.model.PluginModel;
import com.rapid.framework.program.wrapper.AbstractProgramWrapper;

import java.io.File;
import java.net.URL;

/**
 * 插件包装器，微程序包装器的实现类之一，每个插件都有其对应的包装器
 *
 * @author Scave
 */
public class JvmPluginWrapperImpl
        extends AbstractProgramWrapper<PluginModel, PluginDescriptor, JvmPlugin>
        implements JvmPluginWrapper {
    private ClassLoader parentLoader;

    public JvmPluginWrapperImpl(
            PluginModel model, JvmPluginDescriptor descriptor, JvmPlugin plugin) {
        this.model = model;
        this.descriptor = descriptor;
        this.program = plugin;
        this.builtin = true;
    }

    public JvmPluginWrapperImpl(File pluginDir, PluginModel model, ClassLoader parentLoader) throws Exception {
        this.model = model;
        this.parentLoader = parentLoader;
        JvmPluginDescriptor descriptor = new JvmPluginDescriptor();
        descriptor.setPluginDir(pluginDir);
        this.descriptor = descriptor;
    }

    @Override
    @Internal
    public void uninstall() {
        super.uninstall();
    }

    @Override
    protected void loadProgram() throws Exception {
        JvmPluginDescriptor descriptor = (JvmPluginDescriptor) this.descriptor;
        String filepath = descriptor.getProgramDir().getPath() + File.separator + model.getFileName();
        if (parentLoader == null) {
            parentLoader = JvmPluginWrapperImpl.class.getClassLoader();
        }
        //加载Jar
        PluginClassLoader loader = new PluginClassLoader(
                this,
                new URL("file://" + filepath),
                parentLoader
        );
        descriptor.setClassLoader(loader);
        //new一个插件的Application作为插件Context
        String applicationName = null;
        PluginModel.Point point = model.getExtension().getPoint(PluginModel.POINT_NAME_APPLICATION);
        if (point != null) {
            applicationName = point.data.optString("class", null);
        }
        this.program = makeJavaPlugin(applicationName);
    }

    private JavaPlugin makeJavaPlugin(String entryName) {
        if (entryName == null) {
            return new DefaultJavaPlugin();
        }
        try {
            return (JavaPlugin) descriptor.getClassLoader().loadClass(entryName).newInstance();
        } catch (Throwable e) {
            throw new RuntimeException("Unable to create JavaPlugin for "
                    + model.getId() + ": " + e.getMessage());
        }
    }
}
