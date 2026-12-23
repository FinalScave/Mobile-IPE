package com.rapid.extension.impl.activation.project;

import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.extension.impl.activation.ServiceRegistryActivator;
import com.rapid.framework.data.Key;

import org.json.JSONObject;

public class ToolchainActivator extends ServiceRegistryActivator<ToolchainService, Tool> {
    @Override
    public void onInstance(ToolchainService service, Tool instance, JSONObject data) throws Exception {
        String toolKey = data.optString("tool", null);
        assertConfigNotNull(toolKey, "tool");
        service.replaceTool(toolKey, instance);
    }

    @Override
    public Key<ToolchainService> getServiceKey() {
        return ProjectServiceKeys.TOOLCHAIN;
    }
}
