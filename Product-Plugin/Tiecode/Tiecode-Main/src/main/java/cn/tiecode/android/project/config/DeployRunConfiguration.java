package cn.tiecode.android.project.config;

import com.rapid.api.project.NamedProjectVariant;
import com.rapid.api.project.ProjectVariant;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.project.task.deploy.DeployToDesignerTask;

public class DeployRunConfiguration extends TimedRunConfiguration {
    public final static String ID = "deploy-designer";
    public final static String NAME = "更新到设计器";
    public final static String VARIANT_NAME = "designer";
    private final static ProjectVariant VARIANT = new NamedProjectVariant(VARIANT_NAME);

    public DeployRunConfiguration(TiecodeAppProject project) {
        super(project);
    }

    @Override
    public void onStart() {
        super.onStart();
    }

    @Override
    public void onBuildSuccess(String apkPath) {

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
    public ProjectVariant getVariant() {
        return VARIANT;
    }

    @Override
    public String getTaskId() {
        return DeployToDesignerTask.ID;
    }
}
