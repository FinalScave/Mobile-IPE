package com.rapid.extension.impl.activation.project;

import com.rapid.api.project.ProjectFileManager;
import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.file.ProjectFileExtender;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.structure.extension.PSObjectOpeningOption;
import com.rapid.extension.impl.activation.ProjectScopedActivator;
import com.rapid.util.thirdparty.json.JSONUtils;

import org.json.JSONArray;
import org.json.JSONObject;


public class PSObjectOpenOptionActivator extends ProjectScopedActivator<PSObjectOpeningOption> {

    @Override
    public void onNext(PSObjectOpeningOption instance, String identifier, JSONObject data) throws Exception {
        Object fileTypes = data.opt("fileTypes");
        assertConfigNotNull(fileTypes, "fileTypes");
        boolean override = data.optBoolean("override", false);
        if (identifier == null) {
            ProjectFileExtender service = Platform.getService(ProjectServiceKeys.FILE_EXTENSION);
            if (fileTypes instanceof String) {
                if (override) {
                    service.overridePSObjectOpeningOption((String) fileTypes, instance);
                } else {
                    service.addPSObjectOpeningOption(instance, (String) fileTypes);
                }
            } else if (fileTypes instanceof JSONArray) {
                JSONUtils.forEachString((JSONArray) fileTypes, s -> {
                    if (override) {
                        service.overridePSObjectOpeningOption(s, instance);
                    } else {
                        service.addPSObjectOpeningOption(instance, s);
                    }
                });
            }
        } else {
            ProjectManager<?> manager = Platform.getProjectFramework().getManager(identifier);
            assertNotNull(manager, "Cannot find project manager: " + identifier);
            ProjectFileManager<?> provider = manager.getFileManager();
            if (fileTypes instanceof String) {
                if (override) {
                    provider.overridePSObjectOpeningOption((String) fileTypes, instance);
                } else {
                    provider.addPSObjectOpeningOption(instance, (String) fileTypes);
                }
            } else if (fileTypes instanceof JSONArray) {
                JSONUtils.forEachString((JSONArray) fileTypes, s -> {
                    if (override) {
                        provider.overridePSObjectOpeningOption(s, instance);
                    } else {
                        provider.addPSObjectOpeningOption(instance, s);
                    }
                });
            }
        }
    }
}
