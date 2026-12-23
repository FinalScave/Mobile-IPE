package com.rapid.extension.impl.activation;

import com.rapid.api.Platform;
import com.rapid.api.project.ProjectManager;
import com.rapid.framework.program.jvm.PluginWrapper;
import com.rapid.util.thirdparty.json.JSONUtils;
import com.rapid.api.Unit;
import com.rapid.framework.data.Key;
import com.rapid.framework.event.Event;
import com.rapid.framework.extension.assembly.Assembly;
import com.rapid.framework.extension.point.BaseJSONActivator;

import org.json.JSONArray;
import org.json.JSONObject;

public abstract class EventActivator<E extends Event> extends BaseJSONActivator {
    @Override
    public void activate(PluginWrapper<?, ?> wrapper, JSONObject data) throws Exception {
        String className = data.optString("class", null);
        assertConfigNotNull(className, "class");
        ClassLoader loader = wrapper.getDescriptor().getClassLoader();
        E event = Assembly.createInstance(loader, className);
        Key<E> eventKey = getEventKey();
        JSONObject scopeObj = data.optJSONObject("scope");
        if (scopeObj == null) {
            Platform.getFramework().addEvent(eventKey, event);
        } else {
            String unitName = scopeObj.optString("unit", Unit.GLOBAL.name);
            Unit unit;
            if (unitName.equals(Unit.PROJECT.name)) {
                unit = Unit.PROJECT;
            } else {
                unit = Unit.GLOBAL;
            }
            if (unit == Unit.PROJECT) {
                Object identifier = scopeObj.opt("identifier");
                if (identifier == null) {
                    identifier = scopeObj.opt("identifiers");
                }
                assertConfigNotNull(identifier, "identifier");
                if (identifier instanceof String) {
                    ProjectManager<?> manager = Platform.getProjectFramework().getManager((String) identifier);
                    manager.addEvent(eventKey, event);
                } else if (identifier instanceof JSONArray) {
                    JSONUtils.forEachString((JSONArray) identifier, s -> {
                        ProjectManager<?> manager = Platform.getProjectFramework().getManager(s);
                        manager.addEvent(eventKey, event);
                    });
                }
            } else {
                Platform.getFramework().addEvent(eventKey, event);
            }
        }
    }

    public abstract Key<E> getEventKey();
}
