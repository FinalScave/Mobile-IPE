package com.rapid.internal.assembly.program;

import com.rapid.api.framework.program.ProgramServiceKeys;
import com.rapid.api.framework.program.builtin.ProgramService;
import com.rapid.internal.assembly.GlobalServiceAssembler;
import com.rapid.framework.data.Key;

public class ProgramServiceAssembler extends GlobalServiceAssembler<ProgramService> {
    @Override
    public Key<ProgramService> getKey() {
        return ProgramServiceKeys.PROGRAM;
    }
}
