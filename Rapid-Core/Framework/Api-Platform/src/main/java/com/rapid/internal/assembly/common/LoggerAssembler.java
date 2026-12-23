package com.rapid.internal.assembly.common;

import com.rapid.api.framework.common.CommonDataKeys;
import com.rapid.api.logging.Logger;
import com.rapid.framework.Rapid;
import com.rapid.framework.extension.assembly.Assembler;

public class LoggerAssembler implements Assembler<Logger> {
    @Override
    public Logger assemble(int unitId, String identifier) {
        return Rapid.getInstance().getData(CommonDataKeys.LOGGER);
    }
}
