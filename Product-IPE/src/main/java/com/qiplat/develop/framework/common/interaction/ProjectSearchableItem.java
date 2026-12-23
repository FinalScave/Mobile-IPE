package com.qiplat.develop.framework.common.interaction;

import android.content.Context;

import com.rapid.api.framework.common.interaction.BaseSearchableItem;
import com.rapid.api.framework.project.ProjectActionKeys;
import com.rapid.api.graphics.icon.DrawableIcon;
import com.rapid.api.graphics.icon.Icon;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;
import com.rapid.api.project.preview.ProjectPreview;
import com.rapid.api.project.preview.DefaultProjectPreview;
import com.rapid.framework.Rapid;

import java.io.File;

public class ProjectSearchableItem extends BaseSearchableItem {
    private final ProjectManager<?> projectManager;
    private final ProjectPreview projectPreview;

    public ProjectSearchableItem(ProjectManager<?> projectManager, ProjectPreview projectPreview) {
        this.projectManager = projectManager;
        this.projectPreview = projectPreview;
    }

    @Override
    public Icon getIcon() {
        return new DrawableIcon(projectManager.getTypeDescription().getIcon());
    }

    @Override
    public void performClick(Context context) {
        Project newProject = projectManager.newProject();
        File projectDir = ((DefaultProjectPreview) projectPreview).getProjectDir();
        newProject.setProjectDir(projectDir);
        Rapid.getInstance().performAction2(ProjectActionKeys.OPEN_PROJECT, newProject, projectManager);
    }
}
