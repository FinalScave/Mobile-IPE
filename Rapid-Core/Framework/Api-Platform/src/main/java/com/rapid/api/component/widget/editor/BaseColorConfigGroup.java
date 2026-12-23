package com.rapid.api.component.widget.editor;

import com.rapid.util.text.StringUtils;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseColorConfigGroup implements ColorConfigGroup {
    protected final List<ColorConfig> items;

    public BaseColorConfigGroup() {
        this.items = new ArrayList<>();
    }

    public BaseColorConfigGroup(List<ColorConfig> colorConfigs) {
        this.items = colorConfigs;
    }

    @Override
    public String getParentId() {
        return null;
    }

    @Override
    public ColorConfig findConfigItem(String key) {
        for (ColorConfig item : items) {
            if (StringUtils.isEqualIgnoreCase(key, item.key)) {
                return item;
            }
        }
        return null;
    }

    @Override
    public void addConfigItem(ColorConfig item) {
        items.add(item);
    }

    @Override
    public List<ColorConfig> getConfigItems() {
        return items;
    }
}
