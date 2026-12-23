package com.rapid.program.impl.js;

import com.rapid.framework.program.ProgramManager;
import com.rapid.framework.program.agent.ProgramAgent;
import com.rapid.framework.program.js.JSModel;
import com.rapid.framework.program.js.JSProgram;

import java.io.File;

/**
 * Created by Scave on 2024/10/23
 */
public class JSProgramAgent implements ProgramAgent<JSModel, JSProgram, JSProgramWrapper> {
    @Override
    public JSModel createModel() {
        return new JSModel();
    }

    @Override
    public JSProgramWrapper wrapProgram(ProgramManager manager, JSModel model) {
        RhinoJSDescriptor descriptor = new RhinoJSDescriptor(model.getProgramDir());
        JSProgramImpl program = new JSProgramImpl();
        return new JSProgramWrapper(model, descriptor, program);
    }

    @Override
    public void load(ProgramManager manager, JSProgramWrapper wrapper) throws Exception {
        wrapper.load();
        JSModel model = wrapper.getModel();
        File mainJsFile = new File(model.getProgramDir(), model.main);
        wrapper.getDescriptor().getRuntime().runScriptFile(mainJsFile);
        wrapper.initProgram();
    }

    @Override
    public void activate(JSProgramWrapper wrapper) throws Exception {
        wrapper.activate();
    }

    @Override
    public boolean deactivate(JSProgramWrapper wrapper) {
        return wrapper.deactivate();
    }

    @Override
    public void doInstall(JSProgramWrapper wrapper) {
        wrapper.install();
    }

    @Override
    public void doUninstall(JSProgramWrapper wrapper) {
        wrapper.uninstall();
    }
}
