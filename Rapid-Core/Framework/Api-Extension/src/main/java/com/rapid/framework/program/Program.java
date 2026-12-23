package com.rapid.framework.program;

import com.rapid.framework.program.event.ProgramLifecycle;

public interface Program<D extends ProgramDescriptor> extends ProgramLifecycle<D> {
}
