package com.rapid.program.impl.android.activation;

import android.content.Context;

import com.rapid.api.Platform;
import com.rapid.framework.extension.ActivateException;
import com.rapid.framework.extension.ExtensionManager;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.JSONActivator;
import com.rapid.framework.extension.point.ModelActivator;
import com.rapid.framework.extension.point.config.ConfigConverter;
import com.rapid.framework.extension.point.config.JSONConfigConverter;
import com.rapid.framework.extension.point.config.ModelConfigConverter;
import com.rapid.framework.program.ProgramManager;
import com.rapid.framework.program.agent.ProgramAgent;
import com.rapid.framework.program.android.DvmPlugin;
import com.rapid.framework.program.android.DvmPluginWrapper;
import com.rapid.program.impl.android.wrapper.AndroidPluginWrapper;
import com.rapid.framework.program.jvm.model.PluginModel;
import com.rapid.framework.program.wrapper.ProgramWrapper;
import com.rapid.util.TypeUtils;

import org.json.JSONObject;

import java.io.File;

public class PluginAgent implements ProgramAgent<PluginModel, DvmPlugin, DvmPluginWrapper> {
    private final JSONConfigConverter jsonConfigConverter = new JSONConfigConverter();
    private final ModelConfigConverter modelConfigConverter = new ModelConfigConverter();

    @Override
    public PluginModel createModel() {
        return new PluginModel();
    }

    @Override
    public DvmPluginWrapper wrapProgram(
            ProgramManager manager, PluginModel model) {
        File pluginDir = model.getProgramDir();
        Context applicationContext = Platform.getApplicationContext();
        AndroidPluginWrapper wrapper;
        String parent = model.getParent();
        if (parent == null) {
            wrapper = new AndroidPluginWrapper(applicationContext, pluginDir, model);
        } else {
            ClassLoader classLoader = findPluginClassLoader(manager, parent);
            wrapper = new AndroidPluginWrapper(applicationContext, pluginDir, model, classLoader);
        }
        return wrapper;
    }

    @Override
    public void load(ProgramManager manager, DvmPluginWrapper wrapper) throws Exception {
        AndroidPluginWrapper androidPluginWrapper = (AndroidPluginWrapper) wrapper;
        String parent = wrapper.getModel().getParent();
        if (parent != null && androidPluginWrapper.getParentLoader() == null) {
            ClassLoader classLoader = findPluginClassLoader(manager, parent);
            if (classLoader == null) {
                throw new RuntimeException(wrapper.getModel().getName() + "'s parent plugin " + parent + " not found!");
            }
            androidPluginWrapper.setParentLoader(classLoader);
        }
        androidPluginWrapper.load();
        androidPluginWrapper.initProgram();
    }

    @Override
    public void activate(DvmPluginWrapper wrapper) throws Exception {
        activateExtensionPoints(wrapper);
        ((AndroidPluginWrapper) wrapper).activate();
    }

    @Override
    public boolean deactivate(DvmPluginWrapper wrapper) {
        return ((AndroidPluginWrapper) wrapper).deactivate();
    }

    @Override
    public void doInstall(DvmPluginWrapper wrapper) {
        ((AndroidPluginWrapper) wrapper).install();
    }

    @Override
    public void doUninstall(DvmPluginWrapper wrapper) {
        ((AndroidPluginWrapper) wrapper).uninstall();
    }

    private ClassLoader findPluginClassLoader(ProgramManager manager, String id) {
        ProgramWrapper<?, ?, ?> wrapper = manager.findProgramWrapper(id);
        if (wrapper instanceof DvmPluginWrapper) {
            DvmPluginWrapper pluginWrapper = (DvmPluginWrapper) wrapper;
            return pluginWrapper.getDescriptor().getClassLoader();
        }
        return null;
    }

    private ConfigConverter<?> getConfigConverter(Activator<?> activator) {
        if (activator instanceof JSONActivator) {
            return jsonConfigConverter;
        } else if (activator instanceof ModelActivator) {
            return modelConfigConverter;
        }
        return null;
    }

    public void activateExtensionPoints(DvmPluginWrapper wrapper) throws Exception {
        PluginModel.Extension extension = wrapper.getModel().getExtension();
        PluginModel.Point[] points = extension.points;
        for (PluginModel.Point point : points) {
            try {
                activateExtensionPoint(wrapper, point.name, point.data);
            } catch (Exception e) {
                String msg = "Extension point '" + point.name
                        + "' activate failed: " + e.getMessage();
                throw new ActivateException(msg, e);
            }
        }
        //scanApplication(wrapper);
    }

    private void activateExtensionPoint(DvmPluginWrapper wrapper, String pointName, JSONObject configs) throws Exception {
        ExtensionManager extensionManager = Platform.getExtensionManager();
        Activator<?> activator = extensionManager.getPointActivator(pointName);
        if (activator == null) {
            return;
        }
        ConfigConverter<?> converter = getConfigConverter(activator);
        if (converter == null) {
            throw new ActivateException("Cannot find converter for activator of point '" + pointName + "'");
        }
        Object data = converter.convert(activator.getClass(), configs);
        activator.activate(wrapper, TypeUtils.cast(data));
    }

    /*private void scanApplication(PluginWrapper wrapper) throws Exception {
        PluginApplication application = wrapper.getDescriptor().getApplication();
        Class<? extends PluginApplication> clazz = application.getClass();
        Extensions extensions = clazz.getAnnotation(Extensions.class);
        if (extensions == null) {
            return;
        }
        for (Extension extension : extensions.value()) {
            String point = extension.point();
            JSONObject object = new JSONObject();
            for (String config : extension.configs()) {
                int index = config.indexOf('=');
                if (index == -1) {
                    continue;
                }
                String key = config.substring(0, index).trim();
                String value = config.substring(index + 1).trim();
                object.put(key, value);
            }
            activateExtensionPoint(wrapper, point, object);
        }
    }*/
}
