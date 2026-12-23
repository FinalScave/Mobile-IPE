package com.rapid.extension.impl.activation.project;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.lang.engine.LanguageEngine;
import com.rapid.api.project.service.LanguageManager;
import com.rapid.extension.impl.activation.ProjectScopedActivator;

import org.json.JSONObject;

public class LanguageEngineActivator extends ProjectScopedActivator<LanguageEngine> {

    @Override
    public void onNext(LanguageEngine instance, String identifier, JSONObject data) throws Exception {
        String language = data.getString("language");
        if (identifier == null) {
            LanguageManager service = Platform.getService(ProjectServiceKeys.LANGUAGE);
            service.registerEngine(language, instance);
        } else {
            acceptLanguageManager(identifier, languageManager -> {
                languageManager.registerEngine(language, instance);
            });
        }
    }
}
