package com.qiplat.develop.page.project.domain;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.rapid.android.ui.app.SimpleActivity;
import com.rapid.api.Platform;
import com.rapid.api.framework.common.CommonDataKeys;
import com.rapid.api.framework.project.ProjectDataKeys;
import com.rapid.api.framework.project.primary.OpenProjectAction;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;

import java.io.File;

public abstract class AbstractPreheating extends SimpleActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        String projectTypeId = intent.getStringExtra(OpenProjectAction.KEY_PROJECT_TYPE_ID);
        String projectPath = intent.getStringExtra(OpenProjectAction.KEY_PROJECT_PATH);

        ProjectManager<?> projectManager = Platform.getProjectFramework().getFramework(projectTypeId);
        Project project = projectManager.newProject();
        project.setProjectDir(new File(projectPath));
        project.setLastModified(System.currentTimeMillis());

        putData(ProjectDataKeys.PROJECT, project);
        putData(ProjectDataKeys.PROJECT_MANAGER, projectManager);
        putData(CommonDataKeys.ACTIVITY, this);

        intent = new Intent(this, getDomainClass());
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        this.startActivity(intent);
        finish();
    }

    abstract Class<? extends Domain> getDomainClass();
}
