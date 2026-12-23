package studio.java.console.project.task;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.BaseTask;
import com.rapid.api.logging.Logger;

import studio.java.console.project.JavaConsoleProject;

public abstract class JavaConsoleTask extends BaseTask {
    protected JavaConsoleProject project;

    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
        this.project = (JavaConsoleProject) project;
    }
}
