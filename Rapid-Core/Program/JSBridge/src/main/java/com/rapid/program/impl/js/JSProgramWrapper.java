package com.rapid.program.impl.js;

import com.rapid.framework.program.js.JSDescriptor;
import com.rapid.framework.program.js.JSModel;
import com.rapid.framework.program.js.JSProgram;
import com.rapid.framework.program.js.JSRuntime;
import com.rapid.framework.program.wrapper.AbstractProgramWrapper;
import com.rapid.program.impl.js.rhino.RhinoJSRuntime;

/**
 * Created by Scave on 2024/10/23
 */
public class JSProgramWrapper extends AbstractProgramWrapper<JSModel, JSDescriptor, JSProgram> {
    public JSProgramWrapper(JSModel model, JSDescriptor descriptor, JSProgram program) {
        this.model = model;
        this.descriptor = descriptor;
        this.program = program;
    }

    @Override
    protected void loadProgram() throws Exception {
        RhinoJSRuntime runtime = new RhinoJSRuntime();
        ((RhinoJSDescriptor) descriptor).attachJsRuntime(runtime);
        program.attachJsRuntime(runtime);
    }
}
