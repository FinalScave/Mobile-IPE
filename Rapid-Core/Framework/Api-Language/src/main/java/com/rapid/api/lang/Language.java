package com.rapid.api.lang;

import com.rapid.framework.data.HasStringIdAndName;

/**
 * 语言基础接口
 */
public interface Language extends HasStringIdAndName {

    @Override
    String getId();

    @Override
    default String getName() {
        return "Language";
    }
}
