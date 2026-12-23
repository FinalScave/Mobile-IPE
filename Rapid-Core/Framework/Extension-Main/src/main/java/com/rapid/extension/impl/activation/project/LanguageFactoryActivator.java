package com.rapid.extension.impl.activation.project;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.lang.factory.LanguageFactory;
import com.rapid.api.project.service.LanguageManager;
import com.rapid.extension.impl.activation.ProjectScopedActivator;

import org.json.JSONObject;

public class LanguageFactoryActivator extends ProjectScopedActivator<LanguageFactory> {

    @Override
    public void onNext(LanguageFactory instance, String identifier, JSONObject data) throws Exception {
        if (identifier == null) {
            LanguageManager service = Platform.getService(ProjectServiceKeys.LANGUAGE);
            service.registerLanguageFactory(instance);
        } else {
            acceptLanguageManager(identifier, languageManager -> {
                languageManager.registerLanguageFactory(instance);
            });
        }
    }
}
