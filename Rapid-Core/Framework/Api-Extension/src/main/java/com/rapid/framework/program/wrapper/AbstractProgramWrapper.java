package com.rapid.framework.program.wrapper;

import com.rapid.framework.annotation.Property;
import com.rapid.framework.program.Program;
import com.rapid.framework.program.ProgramDescriptor;
import com.rapid.framework.program.model.ProgramModel;
import com.rapid.util.file.FileUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;

public abstract class AbstractProgramWrapper
        <M extends ProgramModel, D extends ProgramDescriptor, P extends Program<D>>
        implements ProgramWrapper<M, D, P> {
    @Property
    protected M model;
    @Property
    protected P program;
    @Property
    protected D descriptor;
    protected boolean builtin = false;
    private boolean isActivated = false;
    private boolean isLoaded = false;

    @Override
    public M getModel() {
        return model;
    }

    @Override
    public P getProgram() {
        return program;
    }

    @Override
    public D getDescriptor() {
        return descriptor;
    }

    @Override
    public boolean isBuiltin() {
        return builtin;
    }


    @Override
    public boolean isActivated() {
        return isActivated;
    }

    @Override
    public boolean isEnabled() {
        return model.isEnabled();
    }

    public void initProgram() {
        if (program == null) {
            return;
        }
        program.onInit(descriptor);
    }

    public void activate() {
        if (program == null) {
            return;
        }
        program.activate();
        isActivated = true;
    }

    public boolean deactivate() {
        if (program == null) {
            return false;
        }
        boolean success = program.deactivate();
        isActivated = false;
        return success;
    }

    public void install() {
        if (program == null) {
            return;
        }
        program.onInstall();
    }

    public void uninstall() {
        FileUtils.delete(descriptor.getProgramDir());
        if (program == null) {
            return;
        }
        program.onUninstall();
    }

    public void setEnabled(boolean enabled) throws IOException, JSONException {
        if (!builtin) {
            model.setEnabled(enabled);
            File propertyFile = new File(descriptor.getProgramDir(), ProgramModel.FILE_PROPERTY);
            String text = FileUtils.readFile(propertyFile);
            JSONObject object = new JSONObject(text);
            object.put(ProgramModel.ENABLED, enabled);
            FileUtils.writeFile(object.toString(3), propertyFile);
        }
    }

    public synchronized void load() throws Exception {
        if (isLoaded) {
            return;
        }
        loadProgram();
        isLoaded = true;
    }

    protected abstract void loadProgram() throws Exception;
}
