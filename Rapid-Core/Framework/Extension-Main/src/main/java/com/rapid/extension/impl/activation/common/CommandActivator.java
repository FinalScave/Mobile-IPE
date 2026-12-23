package com.rapid.extension.impl.activation.common;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.command.Command;
import com.rapid.api.framework.common.command.CommandService;
import com.rapid.extension.impl.activation.ServiceRegistryActivator;
import com.rapid.framework.data.Key;

import org.json.JSONObject;

/**
 * Command扩展点激活器
 */
public class CommandActivator extends ServiceRegistryActivator<CommandService, Command> {

    @Override
    public void onInstance(CommandService service, Command instance, JSONObject data) {
        service.add(instance);
    }

    @Override
    public Key<CommandService> getServiceKey() {
        return CommonServiceKeys.COMMAND;
    }
}
