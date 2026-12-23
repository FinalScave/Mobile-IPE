package com.rapid.extension.impl.activation.project;

import com.rapid.api.Platform;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.lang.OperatorProvider;
import com.rapid.api.project.service.LanguageManager;
import com.rapid.extension.impl.activation.ProjectScopedActivator;

import org.json.JSONObject;

public class OperatorProviderActivator extends ProjectScopedActivator<OperatorProvider> {
    @Override
    public void onNext(OperatorProvider instance, String identifier, JSONObject data) throws Exception {
        String id = data.optString("id", null);
        assertConfigNotNull(id, "id");
        if (identifier == null) {
            LanguageManager service = Platform.getService(ProjectServiceKeys.LANGUAGE);
            service.registerOperatorProvider(id, instance);
        } else {
            acceptLanguageManager(identifier, languageManager -> {
                languageManager.registerOperatorProvider(id, instance);
            });
        }
    }
}
