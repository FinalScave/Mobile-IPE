package com.rapid.program.impl.js;

import com.rapid.framework.program.js.JSDescriptor;
import com.rapid.framework.program.js.JSRuntime;

import java.io.File;

/**
 * Created by Scave on 2024/10/23
 */
public class RhinoJSDescriptor implements JSDescriptor {
    private final File programDir;
    private JSRuntime runtime;

    public RhinoJSDescriptor(File programDir) {
        this.programDir = programDir;
    }

    @Override
    public File getProgramDir() {
        return programDir;
    }

    @Override
    public JSRuntime getRuntime() {
        return runtime;
    }

    public void attachJsRuntime(JSRuntime runtime) {
        this.runtime = runtime;
        runtime.setJavaObject("localPath", programDir.getPath());
    }
}
