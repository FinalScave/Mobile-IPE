package cn.tiecode.foundation.task;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.BaseTask;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.framework.data.Key;

import cn.tiecode.foundation.project.TiecodeProject;

public abstract class TiecodeTask<P extends TiecodeProject> extends BaseTask {
    protected P project;
    protected ToolchainService tools;

    public TiecodeTask(ToolchainService tools) {
        this.tools = tools;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
        this.project = (P) project;
    }

    protected <T extends Tool> T getTool(Key<T> key) {
        return tools.getTool(key);
    }
}
