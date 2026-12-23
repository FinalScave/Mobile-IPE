package com.rapid.api.project.component.running;

import com.rapid.framework.data.HasStringIdAndName;

/**
 * 运行配置接口
 *
 * @author Scave
 */
public interface RunConfiguration extends HasStringIdAndName {
    /**
     * 准备
     *
     * @param presentation 准备运行监听器，准备完毕需进行通知
     */
    void prepare(ReadyPresentation presentation);

    /**
     * 运行项目
     *
     * @param presentation 运行结果监听器，运行完毕需进行通知
     */
    void run(ResultPresentation presentation);

    /**
     * 准备监听器
     */
    interface ReadyPresentation {
        /**
         * 通知以及准备完毕
         *
         * @param autoShowBuildLog 是否自动打开显示构建日志
         */
        void ready(boolean autoShowBuildLog);
    }

    /**
     * 运行结果监听器
     */
    interface ResultPresentation {
        void onSuccess();

        void onFailure();
    }
}
