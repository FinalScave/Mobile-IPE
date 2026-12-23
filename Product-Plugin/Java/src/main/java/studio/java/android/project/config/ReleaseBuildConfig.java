package studio.java.android.project.config;

import com.qiplat.open.ui.widget.dialog.QiBottomListDialog;
import com.rapid.api.project.BaseProject;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.ExecutorResult;

import java.util.List;

import studio.java.android.project.AndroidProject;
import studio.java.android.project.task.build.GenerateAPKTask;

public class ReleaseBuildConfig extends AndroidRunConfig {
    public final static String ID = "android-release-build";
    public final static String NAME = "正式打包";

    private AndroidProject project;

    public ReleaseBuildConfig(AndroidProject rootProject) {
        super(rootProject);
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public void prepare(ReadyPresentation presentation) {
        List<AndroidProject> appModules = getAppModules();
        if (appModules.size() == 1) {
            this.project = appModules.get(0);
            presentation.ready(true);
        } else {
            QiBottomListDialog dialog = QiBottomListDialog.make(getActivity());
            dialog.setTitle("选择模块");
            dialog.setContentItems(appModules, BaseProject::getName, (parent, view, position, id) -> {
                this.project = appModules.get(position);
                presentation.ready(true);
                dialog.dismiss();
            });
        }
    }

    @Override
    public void onResult(ExecutorResult result) {
    }

    @Override
    public ProjectVariant getVariant() {
        return ProjectVariant.RELEASE;
    }

    @Override
    public Project getProject() {
        return project;
    }

    @Override
    public String getTaskId() {
        return GenerateAPKTask.ID;
    }
}
