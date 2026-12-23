package com.rapid.api.framework.common.startup;

import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.annotation.Internal;
import com.rapid.framework.service.Service;
import com.rapid.internal.assembly.common.StartupServiceAssembler;

@Internal
@AssembleBy(StartupServiceAssembler.class)
public interface StartupService extends Service {
    /**
     * 是否为首次启动
     */
    boolean isFirstStart();

    /**
     * 是否已阅读用户协议
     */
    boolean isUserSchemaRead();

    /**
     * 是否使用单机版UI
     */
    boolean useStandaloneUI();

    /**
     * 检查.nomedia文件是否存在
     */
    void ensureNoMediaFile();
}
