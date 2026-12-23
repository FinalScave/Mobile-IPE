package com.rapid.extension.impl.activation.common;

import com.alibaba.fastjson2.annotation.JSONField;

import java.util.Map;

public class DataBeanConfigModel {
    @JSONField(name = "class")
    public String className;

    public String name;

    public Map<String, Object> attributes;
}
