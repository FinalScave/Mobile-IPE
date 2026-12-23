package cn.tiecode.foundation.tool;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.TaskExecutor;

import cn.tiecode.foundation.project.TiecodeProject;
import cn.tiecode.foundation.task.ZipTask;

/**
 * 绳包构建器
 * @author Scave
 */
public class TieLibBuilder {
    private final TiecodeProject project;
    private final Logger logger;

    public TieLibBuilder(TiecodeProject project, Logger logger) {
        this.project = project;
        this.logger = logger;
    }

    public void build(TaskExecutor.OnResultListener listener) {
        TaskExecutor executor = project.getTaskExecutor();
        executor.setProjectVariant(ProjectVariant.UNDEFINED);
        executor.execute(new ZipTask(Platform.getService(ProjectServiceKeys.TOOLCHAIN)), listener);
    }
}
