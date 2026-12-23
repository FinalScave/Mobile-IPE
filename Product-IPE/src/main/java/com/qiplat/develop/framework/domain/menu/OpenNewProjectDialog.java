package com.qiplat.develop.framework.domain.menu;

import android.content.Context;

import com.qiplat.develop.page.main.project.ProjectListView;
import com.qiplat.develop.page.main.project.adapter.ProjectAdapter;
import com.qiplat.open.ui.widget.dialog.QiBottomDialog;
import com.rapid.api.Platform;
import com.rapid.api.project.preview.ProjectPreview;

import java.util.List;

public class OpenNewProjectDialog extends QiBottomDialog {

    private ProjectListView projectListView;
    private ProjectAdapter.OnItemClickListener onItemClickListener;

    public OpenNewProjectDialog(Context context) {
        super(context);
        initDialog(context);
    }

    private void initDialog(Context context) {
        projectListView = new ProjectListView(context);
        if (onItemClickListener != null) {
            projectListView.setOnItemClickListener(onItemClickListener);
        }
        List<ProjectPreview> projectPreviews = Platform.getProjectFramework().getProjectPreviews();
        projectListView.setProjectPreviews(projectPreviews);
        setContentView(projectListView);
    }

    public void setOnItemClickListener(ProjectAdapter.OnItemClickListener listener) {
        if (projectListView != null) {
            projectListView.setOnItemClickListener(listener);
        } else {
            onItemClickListener = listener;
        }
    }
}
