package com.rapid.extension.impl.activation.domain;

import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.editor.EditorThemeService;
import com.rapid.extension.impl.activation.ServiceRegistryActivator;
import com.rapid.framework.data.Key;
import com.rapid.api.component.widget.editor.EditorTheme;

import org.json.JSONObject;

/**
 * 编辑器主题扩展点激活器
 */
public class EditorThemeActivator extends ServiceRegistryActivator<EditorThemeService, EditorTheme> {

    @Override
    public void onInstance(EditorThemeService service, EditorTheme instance, JSONObject data) {
        service.addTheme(instance);
    }

    @Override
    public Key<EditorThemeService> getServiceKey() {
        return DomainServiceKeys.EDITOR_THEME;
    }
}
