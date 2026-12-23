package cn.tiecode.foundation.tool;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.task.ExecutorResult;

import cn.tiecode.foundation.project.TiecodeProject;
import cn.tiecode.foundation.task.CleanTask;

/**
 * 工程缓存清理器
 * @author Scave
 */
public class ProjectCleaner {
    private final TiecodeProject project;
    private final Logger logger;

    public ProjectCleaner(TiecodeProject project, Logger logger) {
        this.project = project;
        this.logger = logger;
    }

    public void clean(OnCleanListener listener) {
        listener.onStart();
        project.getTaskExecutor().execute(new CleanTask(Platform.getService(ProjectServiceKeys.TOOLCHAIN)), (state, executionTimeMs) -> {
            if (state == ExecutorResult.SUCCESS) {
                logger.info("清理完毕，耗时: " + executionTimeMs + "ms");
            } else {
                logger.error("清理失败");
            }
            listener.onFinish();
        });
    }

    public interface OnCleanListener {
        void onStart();
        void onFinish();
    }
}
