package com.qiplat.develop.framework.project.creation;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import com.rapid.api.Unit;
import com.rapid.api.framework.common.intent.RequestCode;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.api.framework.project.primary.ProjectCreationOption;
import com.qiplat.develop.R;
import com.rapid.android.ui.app.RapidActivity;
import com.qiplat.develop.framework.ExtObject;
import com.qiplat.develop.page.project.create.CreateProject;
import com.rapid.framework.Rapid;

public class DirectProjectCreationOption extends ExtObject implements ProjectCreationOption {
    @Override
    public String getName() {
        return getString(R.string.option_create_project_direct);
    }

    @Override
    public void gotoCreateProject() {
        ProjectFramework projectFramework = Rapid.getInstance().getFramework(Unit.Keys.PROJECT);
        if (projectFramework.hasAnyManager()) {
            Activity activity = getActivity();
            Intent intent = new Intent(activity, CreateProject.class);
            ((RapidActivity) activity).mStartActivityForResult(intent, RequestCode.CREATE_PROJECT);
        } else {
            Toast.makeText(getActivity(), R.string.tip_create_project_direct_empty, Toast.LENGTH_LONG).show();
        }
    }
}
