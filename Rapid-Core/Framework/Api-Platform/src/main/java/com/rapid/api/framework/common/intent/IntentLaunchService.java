package com.rapid.api.framework.common.intent;

import android.net.Uri;

import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.data.registry.ListRegistry;
import com.rapid.internal.assembly.common.IntentLaunchServiceAssembler;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.Service;

/**
 * 导入文件功能提供器
 */
@ExtendBy(ExtensionPoints.INTENT_LAUNCH_HANDLER)
@AssembleBy(IntentLaunchServiceAssembler.class)
public interface IntentLaunchService extends Service, ListRegistry<IntentLaunchHandler> {
    /**
     * 获取适用的导入文件选项
     * @param path 文件路径
     * @return 可用的文件导入选项，如果没有，则返回null
     */
    IntentLaunchHandler getAvailableHandler(String path);

    /**
     * 获取适用的导入文件选项
     * @param uri 文件Uri
     * @return 可用的文件导入选项，如果没有，则返回null
     */
    IntentLaunchHandler getAvailableHandler(Uri uri);
}
