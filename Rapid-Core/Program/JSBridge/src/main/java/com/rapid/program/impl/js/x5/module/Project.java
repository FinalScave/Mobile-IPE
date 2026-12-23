package com.rapid.program.impl.js.x5.module;

import android.content.Context;

import com.google.gson.Gson;
import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectActionKeys;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.preview.DefaultProjectPreview;
import com.rapid.api.project.preview.ProjectPreview;
import com.rapid.boot.annotation.JSModule;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@JSModule
public class Project extends Module {
    public Project(Context applicationContext) {
        super(applicationContext);
    }

    public String getProjects() {
        List<ProjectPreview> previews = Platform.getProjectFramework().getProjectPreviews();
        List<ForJsProjectModel> models = new ArrayList<>();
        for (ProjectPreview preview : previews) {
            ForJsProjectModel model = new ForJsProjectModel();
            model.path = ((DefaultProjectPreview) preview).getProjectDir().getPath();
            model.name = preview.getName();
            model.typeId = preview.getTypeId();
            model.typeName = preview.getType();
            models.add(model);
        }
        return new Gson().toJson(models);
    }

    public void open(String path) {
        try {
            DefaultProjectPreview projectPreview = new DefaultProjectPreview(new File(path));
            ProjectManager<?> manager = Platform.getProjectFramework().getManager(projectPreview.getTypeId());
            if (manager == null) {
                return;
            }
            com.rapid.api.project.Project newProject = manager.newProject();
            newProject.setProjectDir(projectPreview.getProjectDir());
            Platform.getFramework().performAction2(ProjectActionKeys.OPEN_PROJECT, newProject, manager);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class ForJsProjectModel {
        public String path;
        public String name;
        public String typeId;
        public String typeName;

    }
}
