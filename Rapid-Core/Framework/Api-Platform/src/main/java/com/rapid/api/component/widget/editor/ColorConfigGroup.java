package com.rapid.api.component.widget.editor;

import com.rapid.framework.data.HasStringName;
import com.rapid.util.function.Copyable;

import java.util.List;

public interface ColorConfigGroup extends HasStringName, Copyable<ColorConfigGroup> {
    public final static String ID_BASIC = "basic";

    /**
     * 获取配置组的语言ID
     * @return ID
     */
    String getLanguageId();

    /**
     * 获取配置组继承的父配置组ID，在颜色配置项中默认可以指定使用父配置组中的颜色
     */
    String getParentId();

    /**
     * 获取配置组名称
     * @return 配置组名称
     */
    @Override
    String getName();

    /**
     * 置入一个颜色配置项
     * @param item 颜色配置项
     */
    void addConfigItem(ColorConfig item);

    /**
     * 通过Key查找颜色配置项
     * @param key 键名
     */
    ColorConfig findConfigItem(String key);

    /**
     * 获取颜色配置项集合
     */
    List<ColorConfig> getConfigItems();

    /**
     * 获取主题调整示例代码
     */
    SampleCode getSampleCode(EditorTheme editorTheme);
}
