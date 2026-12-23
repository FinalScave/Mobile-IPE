package com.rapid.api.framework.common.setting;

import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.data.registry.ListRegistry;
import com.rapid.internal.assembly.common.SettingsServiceAssembler;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.Service;

@ExtendBy(ExtensionPoints.SETTINGS_BUILDER)
@AssembleBy(SettingsServiceAssembler.class)
public interface SettingsService extends Service, ListRegistry<SettingsBuilder> {
    /**
     * 获取指定ID的设置项构建器对象
     * @param id ID
     * @return SettingsBuilder实例
     */
    SettingsBuilder getBuilder(String id);

    /**
     * 获取指定ID下包含的所有设置项构建器对象
     * @param parentId 父ID
     * @return SettingsBuilder集合
     */
    Iterable<SettingsBuilder> getChildBuilders(String parentId);
}
