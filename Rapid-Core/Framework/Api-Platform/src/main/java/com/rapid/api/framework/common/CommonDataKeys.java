package com.rapid.api.framework.common;

import android.app.Activity;
import android.content.Context;

import com.rapid.api.logging.Logger;
import com.rapid.framework.data.Key;

/**
 * 基础数据的键名
 * @author Scave
 */
public interface CommonDataKeys {
    /**
     * Application所处上下文
     */
    Key<Context> APPLICATION_CONTEXT = new Key<>(Context.class);

    /**
     * 当前所处上下文
     */
    Key<Activity> ACTIVITY = new Key<>(Activity.class);

    /**
     * 日志输出器
     */
    String NAME_LOGG_SYSTEM = "system";
    Key<Logger> LOGGER = new Key<>(Logger.class, NAME_LOGG_SYSTEM);
}