package com.rapid.internal.assembly.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.command.CommandService;
import com.rapid.framework.data.Key;
import com.rapid.internal.assembly.GlobalServiceAssembler;

public class CommandServiceAssembler extends GlobalServiceAssembler<CommandService> {
    @Override
    public Key<CommandService> getKey() {
        return CommonServiceKeys.COMMAND;
    }
}
