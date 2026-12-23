package studio.java.android.project.config;

import com.qiplat.open.ui.widget.dialog.QiBottomListDialog;
import com.rapid.api.Platform;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.logging.AndroidLogMessage;
import com.rapid.api.project.BaseProject;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.ExecutorResult;
import com.rapid.api.project.task.TaskState;

import java.util.ArrayList;
import java.util.List;

import studio.java.android.project.AndroidProject;
import studio.java.android.project.task.bundle.BundleAARTask;
import studio.java.api.project.JavaProject;

public class BuildAARConfig extends AndroidRunConfig {
    public final static String ID = "android-build-aar";
    public final static String NAME = "构建AAR";

    private AndroidProject project;

    public BuildAARConfig(AndroidProject project) {
        super(project);
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public void prepare(ReadyPresentation presentation) {
        List<AndroidProject> modules = new ArrayList<>();
        if (getRootProject() == null || getRootProject().getSubProjects() == null) {
            getLogger().log(new AndroidLogMessage("无可以构建为AAR的模块"));
            setTaskState(TaskState.NO_SOURCE);
            Platform.getService(DomainServiceKeys.PAGE).openBuildLogPage();
            return;
        }
        for (JavaProject subProject : getRootProject().getSubProjects()) {
            if (subProject instanceof AndroidProject && !((AndroidProject) subProject).isAppModule()) {
                modules.add(((AndroidProject) subProject));
            }
        }
        if (modules.size() == 1) {
            this.project = modules.get(0);
            presentation.ready(true);
        } else if (modules.size() == 0) {
            getLogger().info("无可以构建为AAR的模块");
            setTaskState(TaskState.NO_SOURCE);
            Platform.getService(DomainServiceKeys.PAGE).openBuildLogPage();
        } else {
            QiBottomListDialog dialog =  QiBottomListDialog.make(getActivity());
            dialog.setTitle("选择模块");
            dialog.setContentItems(modules, BaseProject::getName, (parent, view, position, id) -> {
                this.project = modules.get(position);
                presentation.ready(true);
                dialog.dismiss();
            });
        }
    }

    @Override
    public void run(ResultPresentation presentation) {
        super.run(presentation);
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public void onResult(ExecutorResult result) {
        if (result == ExecutorResult.SUCCESS) {
            BundleAARTask bundleAARTask = (BundleAARTask) project.getTasks().getTask(BundleAARTask.ID);
            getLogger().log(new AndroidLogMessage("已打包AAR至:" + bundleAARTask.getAARPath()));
        }
    }

    @Override
    public ProjectVariant getVariant() {
        return ProjectVariant.DEBUG;
    }

    @Override
    public Project getProject() {
        return project;
    }

    @Override
    public String getTaskId() {
        return BundleAARTask.ID;
    }
}
