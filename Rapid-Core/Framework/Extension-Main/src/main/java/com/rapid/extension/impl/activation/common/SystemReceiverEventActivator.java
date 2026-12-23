package com.rapid.extension.impl.activation.common;

import com.rapid.api.framework.common.CommonEventKeys;
import com.rapid.api.framework.common.receiver.SystemReceiverEvent;
import com.rapid.extension.impl.activation.EventActivator;
import com.rapid.framework.data.Key;

public class SystemReceiverEventActivator extends EventActivator<SystemReceiverEvent> {

    @Override
    public Key<SystemReceiverEvent> getEventKey() {
        return CommonEventKeys.SYSTEM_RECEIVER;
    }
}
