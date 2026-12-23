package com.rapid.internal.assembly.program;

import com.rapid.api.framework.program.ProgramServiceKeys;
import com.rapid.api.framework.program.form.PluginPageService;
import com.rapid.internal.assembly.GlobalServiceAssembler;
import com.rapid.framework.data.Key;

public class PluginFormServiceAssembler extends GlobalServiceAssembler<PluginPageService> {

    @Override
    public Key<PluginPageService> getKey() {
        return ProgramServiceKeys.PLUGIN_PAGE;
    }
}
