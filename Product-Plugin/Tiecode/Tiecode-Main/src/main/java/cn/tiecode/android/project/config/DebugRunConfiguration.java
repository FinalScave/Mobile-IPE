package cn.tiecode.android.project.config;

import com.rapid.api.project.ProjectVariant;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.project.task.zipalign.ZipAlignTask;

public class DebugRunConfiguration extends ToInstallRunConfiguration {
    public final static String ID = "debug-run";
    public final static String NAME = "调试打包运行";

    public DebugRunConfiguration(TiecodeAppProject project) {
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
        return ProjectVariant.DEBUG;
    }

    @Override
    public String getTaskId() {
        return ZipAlignTask.ID;
    }
}
