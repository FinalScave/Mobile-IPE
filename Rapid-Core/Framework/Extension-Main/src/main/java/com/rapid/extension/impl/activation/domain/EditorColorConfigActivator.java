package com.rapid.extension.impl.activation.domain;

import com.rapid.api.component.widget.editor.ColorConfigGroup;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.editor.EditorThemeService;
import com.rapid.extension.impl.activation.ServiceRegistryActivator;
import com.rapid.framework.data.Key;

import org.json.JSONObject;

/**
 * 编辑器颜色配置组激活器
 */
public class EditorColorConfigActivator extends ServiceRegistryActivator<EditorThemeService, ColorConfigGroup> {

    @Override
    public void onInstance(EditorThemeService service, ColorConfigGroup instance, JSONObject data) throws Exception {
        service.addColorConfigGroup(instance);
    }

    @Override
    public Key<EditorThemeService> getServiceKey() {
        return DomainServiceKeys.EDITOR_THEME;
    }
}
