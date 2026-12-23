package com.rapid.extension.impl.activation.project;

import com.rapid.api.project.ProjectFileManager;
import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.file.ProjectFileExtender;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.structure.extension.PSObjectExpansionCase;
import com.rapid.extension.impl.activation.ProjectScopedActivator;
import com.rapid.util.thirdparty.json.JSONUtils;

import org.json.JSONArray;
import org.json.JSONObject;

public class PSObjectExpandOptionActivator extends ProjectScopedActivator<PSObjectExpansionCase> {

    @Override
    public void onNext(PSObjectExpansionCase instance, String identifier, JSONObject data) throws Exception {
        Object fileTypes = data.opt("fileTypes");
        assertConfigNotNull(fileTypes, "fileTypes");
        if (identifier == null) {
            ProjectFileExtender service = Platform.getService(ProjectServiceKeys.FILE_EXTENSION);
            if (fileTypes instanceof String) {
                service.addPSObjectExpansionCase(instance, (String) fileTypes);
            } else if (fileTypes instanceof JSONArray) {
                JSONUtils.forEachString((JSONArray) fileTypes, s -> {
                    service.addPSObjectExpansionCase(instance, s);
                });
            }
        } else {
            ProjectManager<?> manager = Platform.getProjectFramework().getManager(identifier);
            ProjectFileManager<?> provider = manager.getFileManager();
            if (fileTypes instanceof String) {
                provider.addPSObjectExpansionCase(instance, (String) fileTypes);
            } else if (fileTypes instanceof JSONArray) {
                JSONUtils.forEachString((JSONArray) fileTypes, s -> {
                    provider.addPSObjectExpansionCase(instance, s);
                });
            }
        }
    }
}
