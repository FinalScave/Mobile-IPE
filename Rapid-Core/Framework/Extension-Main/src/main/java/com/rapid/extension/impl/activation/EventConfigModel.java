package com.rapid.extension.impl.activation;

import com.alibaba.fastjson2.annotation.JSONField;

/**
 * 事件配置模型
 */
public class EventConfigModel {
    @JSONField(name = "class")
    public String className;
    public ScopeConfigModel scope;
}
