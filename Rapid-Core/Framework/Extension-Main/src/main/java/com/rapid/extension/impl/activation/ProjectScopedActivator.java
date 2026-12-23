package com.rapid.extension.impl.activation;

import com.rapid.api.Platform;
import com.rapid.api.Unit;
import com.rapid.api.project.service.LanguageManager;
import com.rapid.api.project.ProjectManager;
import com.rapid.framework.extension.assembly.Assembly;
import com.rapid.framework.extension.point.BaseJSONActivator;
import com.rapid.framework.program.jvm.PluginWrapper;
import com.rapid.util.function.Consumer;

import org.json.JSONArray;
import org.json.JSONObject;

public abstract class ProjectScopedActivator<InstanceType> extends BaseJSONActivator {

    public abstract void onNext(InstanceType instance, String identifier, JSONObject data) throws Exception;

    @Override
    public void activate(PluginWrapper<?, ?> wrapper, JSONObject data) throws Exception {
        String className = data.optString("class", null);
        assertConfigNotNull(className, "class");
        JSONObject scopeObj = data.optJSONObject("scope");
        ClassLoader loader = wrapper.getDescriptor().getClassLoader();
        InstanceType instance = Assembly.createInstance(loader, className);
        assertInstanceNotNull(instance, className);
        if (scopeObj == null) {
            onNext(instance, null, data);
        } else  {
            String unit = scopeObj.getString("unit").toLowerCase();
            if (unit.equals(Unit.PROJECT.name)) {
                Object identifier = scopeObj.opt("identifier");
                if (identifier == null) {
                    identifier = scopeObj.opt("identifiers");
                }
                if (identifier instanceof String) {
                    onNext(instance, (String) identifier, data);
                } else if (identifier instanceof JSONArray) {
                    JSONArray array = (JSONArray) identifier;
                    for (int i = 0; i < array.length(); i++) {
                        String string = array.getString(i);
                        onNext(instance, string, data);
                    }
                }
            }
        }
    }

    protected void acceptLanguageManager(String identifier, Consumer<LanguageManager> consumer) {
        ProjectManager<?> projectManager = Platform.getProjectFramework().getManager(identifier);
        if (projectManager == null) {
            return;
        }
        LanguageManager languageManager = projectManager.getService(LanguageManager.class);
        if (languageManager != null) {
            consumer.accept(languageManager);
        }
    }
}
