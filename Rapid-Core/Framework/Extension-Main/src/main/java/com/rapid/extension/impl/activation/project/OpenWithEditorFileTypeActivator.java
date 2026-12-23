package com.rapid.extension.impl.activation.project;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.file.DefaultOpeningOption;
import com.rapid.api.framework.project.file.ProjectFileExtender;
import com.rapid.framework.extension.point.BaseJSONActivator;
import com.rapid.framework.program.jvm.PluginWrapper;
import com.rapid.util.thirdparty.json.JSONUtils;

import org.json.JSONArray;
import org.json.JSONObject;

public class OpenWithEditorFileTypeActivator extends BaseJSONActivator {
    @Override
    public void activate(PluginWrapper<?, ?> wrapper, JSONObject data) throws Exception {
        Object fileTypes = data.opt("fileTypes");
        assertConfigNotNull(fileTypes, "fileTypes");
        ProjectFileExtender service = Platform.getService(ProjectServiceKeys.FILE_EXTENSION);
        if (fileTypes instanceof String) {
            service.addPSObjectOpeningOption(DefaultOpeningOption.INSTANCE, (String) fileTypes);
        } else if (fileTypes instanceof JSONArray) {
            JSONUtils.forEachString((JSONArray) fileTypes, s -> {
                service.addPSObjectOpeningOption(DefaultOpeningOption.INSTANCE, s);
            });
        }
    }
}
