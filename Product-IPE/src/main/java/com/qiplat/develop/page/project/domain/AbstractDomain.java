package com.qiplat.develop.page.project.domain;

import android.os.Bundle;

import androidx.annotation.Nullable;

import com.rapid.android.ui.app.RapidActivity;
import com.rapid.api.framework.project.ProjectDataKeys;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectManager;

public abstract class AbstractDomain extends RapidActivity {
    protected Project project;
    protected ProjectManager<?> projectManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.project = getData(ProjectDataKeys.PROJECT);
        this.projectManager = getData(ProjectDataKeys.PROJECT_MANAGER);
        if (project == null || projectManager == null) {
            mFinish();
            return;
        }
    }
    /*
    protected IMultiProjectService multiProjectService;

    private OpenedProjectBean projectBean;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        this.project = getData(ProjectDataKeys.PROJECT);
        this.projectManager = getData(ProjectDataKeys.PROJECT_MANAGER);
        if (project == null || projectManager == null) {
            mFinish();
            return;
        }

        multiProjectService = App.multiProjectService;
        recordCurrentProject();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            setTaskDescription(new ActivityManager.TaskDescription(project.getName(), R.mipmap.ic_launcher));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        removeOpenedProject(projectBean);
    }

    public List<OpenedProjectBean> getOpenedProjects() {
        if (multiProjectService != null) {
            try {
                return multiProjectService.getOpenedProjects();
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public void addOpenedProject(OpenedProjectBean bean) {
        if (multiProjectService != null) {
            try {
                multiProjectService.registerOpenedProject(bean);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    public void removeOpenedProject(OpenedProjectBean bean) {
        if (multiProjectService != null) {
            try {
                multiProjectService.removeOpenedProject(bean);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    private void recordCurrentProject() {
        projectBean = new OpenedProjectBean();
        projectBean.klass = this.getClass().getSimpleName();
        projectBean.name = project.getName();
        projectBean.path = project.getProjectDir().getPath();
        projectBean.typeId = projectManager.getIdentifier();
        Drawable icon = projectManager.getTypeDescription().getIcon();
        if (icon != null) {
            projectBean.icon = BitmapUtils.fromDrawable(icon);
        }
        addOpenedProject(projectBean);
    }

    private String getCurrentProcessName(Context context) {
        int pid = android.os.Process.myPid();
        ActivityManager mActivityManager = (ActivityManager) context
                .getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningAppProcessInfo appProcess : mActivityManager
                .getRunningAppProcesses()) {
            if (appProcess.pid == pid) {
                return appProcess.processName;
            }
        }
        return null;
    }
    */
}
