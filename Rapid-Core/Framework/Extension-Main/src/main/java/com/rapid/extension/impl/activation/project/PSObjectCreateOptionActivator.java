package com.rapid.extension.impl.activation.project;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.file.ProjectFileExtender;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.structure.extension.PSObjectCreationOption;
import com.rapid.extension.impl.activation.ProjectScopedActivator;

import org.json.JSONObject;

public class PSObjectCreateOptionActivator extends ProjectScopedActivator<PSObjectCreationOption> {

    @Override
    public void onNext(PSObjectCreationOption instance, String identifier, JSONObject data) throws Exception {
        if (identifier == null) {
            ProjectFileExtender provider = Platform.getService(ProjectServiceKeys.FILE_EXTENSION);
            provider.addPSObjectCreationOption(instance);
        } else {
            ProjectManager<?> manager = Platform.getProjectFramework().getManager(identifier);
            manager.getFileManager().addPSObjectCreationOption(instance);
        }
    }
}
