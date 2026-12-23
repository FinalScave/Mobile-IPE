package studio.java.android.project.config;

import com.qiplat.open.ui.widget.dialog.QiBottomListDialog;
import com.rapid.api.project.BaseProject;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.ExecutorResult;
import java.io.File;
import java.util.List;

import studio.java.android.project.AndroidProject;
import studio.java.android.project.task.build.GenerateQiPluginTask;

public class BuildQiPluginConfig extends AndroidRunConfig {
    public final static String ID = "android-build-plugin";
    public final static String NAME = "构建书契插件";

    private AndroidProject project;

    public BuildQiPluginConfig(AndroidProject rootProject) {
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
    public void run(ResultPresentation presentation) {
        String configFileName = "META-INF/program.json";
        if (!new File(project.getResourceDir(), configFileName).exists()) {
            getLogger().error("未在src/main/resources目录下找到" + configFileName);
            presentation.onFailure();
            return;
        }
        super.run(presentation);
    }

    @Override
    public void onResult(ExecutorResult result) {
        if (result == ExecutorResult.SUCCESS) {
            GenerateQiPluginTask task =
                    (GenerateQiPluginTask) project.getTasks().getTask(GenerateQiPluginTask.ID);
            File pluginFile = task.getPluginOutputFile();
            getLogger().info("已生成到" + pluginFile);
        }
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
        return GenerateQiPluginTask.ID;
    }
}
