package com.rapid.program.impl.android.wrapper;

import android.content.Context;
import android.content.res.AssetManager;
import android.content.res.Resources;

import com.rapid.framework.annotation.Internal;
import com.rapid.framework.extension.assembly.Assembly;
import com.rapid.framework.program.android.DvmPlugin;
import com.rapid.framework.program.android.DvmPluginDescriptor;
import com.rapid.framework.program.android.DvmPluginWrapper;
import com.rapid.framework.program.android.app.DefaultPluginApp;
import com.rapid.framework.program.android.app.PluginApplication;
import com.rapid.program.impl.android.loader.PluginClassLoader;
import com.rapid.program.impl.android.util.PluginManifestUtil;
import com.rapid.framework.program.jvm.model.PluginModel;
import com.rapid.framework.program.wrapper.AbstractProgramWrapper;
import com.rapid.util.android.EnvUtils;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.lang.reflect.Method;

/**
 * Android插件包装器，微程序包装器的实现类之一，每个插件都有其对应的包装器
 *
 * @author Scave
 */
public class AndroidPluginWrapper
        extends AbstractProgramWrapper<PluginModel, DvmPluginDescriptor, DvmPlugin>
        implements DvmPluginWrapper {
    private Context applicationContext;
    private ClassLoader parentLoader;

    public AndroidPluginWrapper(
            PluginModel model, AndroidPluginDescriptor descriptor, PluginApplication plugin) {
        this.model = model;
        this.descriptor = descriptor;
        descriptor.setApplication(plugin);
        this.program = plugin;
        this.builtin = true;
    }

    public AndroidPluginWrapper(Context context, File pluginDir, PluginModel model) {
        this(context, pluginDir, model, null);
    }

    public AndroidPluginWrapper(Context context, File pluginDir, PluginModel model, ClassLoader parentLoader) {
        this.applicationContext = context;
        this.model = model;
        this.parentLoader = parentLoader;
        AndroidPluginDescriptor descriptor = new AndroidPluginDescriptor();
        descriptor.setPluginDir(pluginDir);
        descriptor.setLibraryDir(EnvUtils.getPluginLibDir(context, model.getId()));
        this.descriptor = descriptor;
    }

    public ClassLoader getParentLoader() {
        return parentLoader;
    }

    public void setParentLoader(ClassLoader parentLoader) {
        this.parentLoader = parentLoader;
    }

    @Override
    @Internal
    public void uninstall() {
        super.uninstall();
        FileUtils.delete(descriptor.getLibraryDir().getParentFile());
    }

    @Override
    protected void loadProgram() throws Exception {
        if (builtin) {
            return;
        }
        AndroidPluginDescriptor descriptor = (AndroidPluginDescriptor) this.descriptor;
        String apkPath = descriptor.getProgramDir().getPath() + File.separator + model.getFileName();
        //初始化PluginContent(此为可选项，目前还不支持插件配置activity)
        try {
            PluginManifestUtil.initPluginContent(applicationContext, apkPath, descriptor);
        } catch (Exception e) {
            e.printStackTrace();
        }
        //设置资源管理器
        try {
            AssetManager manager = AssetManager.class.newInstance();
            Method addAssetPath = manager.getClass().getMethod("addAssetPath", String.class);
            addAssetPath.invoke(manager, apkPath);
            descriptor.setAssetManager(manager);
            Resources parentRes = applicationContext.getResources();
            Resources res = new Resources(manager, parentRes.getDisplayMetrics(), parentRes.getConfiguration());
            descriptor.setResources(res);
        } catch (Exception e) {
            throw new RuntimeException("Unable to create Resources&Assets for " + model.getId() + " : " + e.getMessage());
        }
        File libDir = EnvUtils.getPluginLibDir(applicationContext, model.getId());
        if (parentLoader == null) {
            parentLoader = applicationContext.getClassLoader();
        }
        //加载DEX
        PluginClassLoader loader = new PluginClassLoader(
                this,
                apkPath,
                descriptor.getProgramDir().getPath(),
                libDir.getPath(),
                parentLoader
        );
        descriptor.setClassLoader(loader);
        this.descriptor = descriptor;
        //new一个插件的Application作为插件Context
        String applicationName = null;
        PluginModel.Point point = model.getExtension().getPoint(PluginModel.POINT_NAME_APPLICATION);
        if (point != null) {
            applicationName = point.data.optString("class", null);
        }
        PluginApplication app = makeApplication(applicationName);
        app.attachBaseContext(applicationContext);
        app.setAssets(descriptor.getAssetManager());
        app.setResources(descriptor.getResources());
        descriptor.setApplication(app);
        this.program = app;
    }

    private PluginApplication makeApplication(String applicationName) {
        if (applicationName == null) {
            return new DefaultPluginApp();
        }
        try {
            return Assembly.createInstance(descriptor.getClassLoader(), applicationName);
        } catch (Throwable e) {
            throw new RuntimeException("Unable to create Application for "
                    + model.getId() + ": " + e.getMessage());
        }
    }
}
