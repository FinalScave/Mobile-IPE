package cn.tiecode.android.project.config;

import com.rapid.api.project.ProjectVariant;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.project.task.zipalign.ZipAlignTask;

public class ReleaseRunConfiguration extends ToInstallRunConfiguration {
    public final static String ID = "release-run";
    public final static String NAME = "正式打包运行";

    public ReleaseRunConfiguration(TiecodeAppProject project) {
        super(project);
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
        return ProjectVariant.RELEASE;
    }

    @Override
    public String getTaskId() {
        return ZipAlignTask.ID;
    }
}
