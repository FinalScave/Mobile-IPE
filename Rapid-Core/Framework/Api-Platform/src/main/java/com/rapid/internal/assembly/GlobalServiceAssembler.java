package com.rapid.internal.assembly;

import com.rapid.framework.Rapid;
import com.rapid.framework.data.Key;
import com.rapid.framework.extension.assembly.Assembler;
import com.rapid.framework.service.Service;

public abstract class GlobalServiceAssembler<T extends Service> implements Assembler<T> {
    @Override
    public final T assemble(int unitId, String identifier) {
        return Rapid.getInstance().getService(getKey());
    }

    public abstract Key<T> getKey();
}
