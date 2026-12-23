package studio.java.android.project.task.build;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.DefaultTaskExecutor;
import com.rapid.api.project.task.TaskExecutor;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Logger;

import java.io.File;

import studio.java.android.project.task.AndroidTask;
import studio.java.android.project.task.bundle.BundleAARTask;
import studio.java.api.project.dependency.ProjectDependency;

public class PreBuildTask extends AndroidTask {
    public final static String ID = "preBuild";
    public final static String NAME = "模块预编译";

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
        if (this.project.isAppModule()
                && this.project.getDependencyHandler().getProjectDependencies().size() == 0) {
            setState(TaskState.NO_SOURCE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        TaskExecutor executor;
        //编译 Library Module 为 aar
        for (ProjectDependency projectDependency : project.getDependencyHandler().getProjectDependencies()) {
            BundleAARTask bundleAARTask =
                    (BundleAARTask) projectDependency.getProject().getTasks().getTask(BundleAARTask.ID);
            executor = new DefaultTaskExecutor(projectDependency.getProject(), logger);
            executor.setProjectVariant(variant);
            executor.executeSync(bundleAARTask);
            try {
                projectDependency.addProjectBundleFile(new File(bundleAARTask.getAARPath()));
            } catch (Exception e) {
                throw new TaskInterruptError(e);
            }
        }
        if (!this.project.isAppModule()) {
            executor = new DefaultTaskExecutor(project, logger);
            executor.setProjectVariant(variant);
            executor.executeSync(project.getTasks().getTask(BundleAARTask.ID));
        }
    }
}
