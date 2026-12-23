package com.qiplat.develop.framework.common.setting;

import com.rapid.api.ext.framework.ReducibleListRegistry;
import com.rapid.api.framework.common.setting.SettingsBuilder;
import com.rapid.api.framework.common.setting.SettingsService;
import com.rapid.util.text.StringUtils;
import com.rapid.framework.data.registry.DefaultListRegistry;

import java.util.ArrayList;
import java.util.List;

public class SettingsServiceImpl extends ReducibleListRegistry<SettingsBuilder> implements SettingsService {

    public SettingsServiceImpl() {
        add(new AppearanceSettingsBuilder());
        add(new EditorSettingsBuilder());
        add(new AboutSettingsBuilder());
    }

    @Override
    public SettingsBuilder getBuilder(String id) {
        for (SettingsBuilder builder : list) {
            if (StringUtils.isEqual(builder.getId(), id)) {
                return builder;
            }
        }
        return null;
    }

    @Override
    public Iterable<SettingsBuilder> getChildBuilders(String parentId) {
        List<SettingsBuilder> result = new ArrayList<>();
        for (SettingsBuilder builder : list) {
            if (StringUtils.isEqual(builder.getParentId(), parentId)) {
                result.add(builder);
            }
        }
        return result;
    }
}
