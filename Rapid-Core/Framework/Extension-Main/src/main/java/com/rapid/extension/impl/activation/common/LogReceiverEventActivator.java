package com.rapid.extension.impl.activation.common;

import com.rapid.api.framework.common.CommonEventKeys;
import com.rapid.api.framework.common.receiver.LogReceiverEvent;
import com.rapid.extension.impl.activation.EventActivator;
import com.rapid.framework.data.Key;


public class LogReceiverEventActivator extends EventActivator<LogReceiverEvent> {

    @Override
    public Key<LogReceiverEvent> getEventKey() {
        return CommonEventKeys.LOG_RECEIVER;
    }
}
