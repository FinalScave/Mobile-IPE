package studio.java.android.project.task;

import com.rapid.api.Platform;
import com.rapid.api.framework.ServiceKeys;
import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.BaseTask;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.framework.data.Key;

import studio.java.android.project.AndroidProject;

public abstract class AndroidTask extends BaseTask {
    protected AndroidProject project;
    protected ToolchainService tools;

    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
        this.project = (AndroidProject) project;
    }

    protected <T extends Tool> T getTool(Key<T> key) {
        if (tools == null) {
            tools = Platform.getService(ServiceKeys.TOOLCHAIN);
        }
        return tools.getTool(key);
    }

}
