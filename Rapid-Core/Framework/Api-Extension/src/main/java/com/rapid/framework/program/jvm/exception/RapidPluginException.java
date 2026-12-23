package com.rapid.framework.program.jvm.exception;

import com.rapid.framework.program.jvm.model.PluginModel;

public class RapidPluginException extends RuntimeException {

    public PluginModel model;
    public String className;

    public RapidPluginException(PluginModel model, String className) {
        super();
        this.model = model;
        this.className = className;
    }

    public RapidPluginException(PluginModel model, String className, Throwable cause) {
        super("Please contact plugin developer", cause);
        this.model = model;
        this.className = className;
    }

    public PluginModel getModel() {
        return model;
    }

    public String getClassName() {
        return className;
    }

    public String getDescription() {
        return "[Plugin: " + model.getName() + ", Path: "
                + model.getProgramDir() +  ", Class: " + className + "]";
    }
}
