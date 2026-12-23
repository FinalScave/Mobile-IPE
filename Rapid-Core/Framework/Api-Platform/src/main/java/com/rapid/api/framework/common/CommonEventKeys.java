package com.rapid.api.framework.common;

import com.rapid.api.framework.common.receiver.LogReceiverEvent;
import com.rapid.api.framework.common.receiver.SystemReceiverEvent;
import com.rapid.framework.data.Key;

public interface CommonEventKeys {

    /**
     * 日志接收器被创建
     */
    Key<LogReceiverEvent> LOG_RECEIVER = new Key<>(LogReceiverEvent.class);

    /**
     * 系统广播接收器被创建
     */
    Key<SystemReceiverEvent> SYSTEM_RECEIVER = new Key<>(SystemReceiverEvent.class);
}
