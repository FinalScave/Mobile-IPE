package com.rapid.api.project.component.running;

/**
 * 基础运行配置类
 */
public abstract class BaseRunConfiguration implements RunConfiguration {

    @Override
    public void prepare(ReadyPresentation presentation) {
        presentation.ready(true);
    }
}
