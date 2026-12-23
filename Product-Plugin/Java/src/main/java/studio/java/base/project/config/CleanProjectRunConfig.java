package studio.java.base.project.config;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.component.running.TaskRunConfiguration;
import com.rapid.api.project.task.ExecutorResult;

import studio.java.R;
import studio.java.base.project.task.clean.CleanBuildTask;
import studio.java.base.util.ContextLocal;

public class CleanProjectRunConfig extends TaskRunConfiguration {
    public final static String ID = "cleanBuildCache";

    private Project project;

    public CleanProjectRunConfig(Project project) {
        this.project = project;
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return ContextLocal.currentContext().getString(R.string.run_clean);
    }

    @Override
    public void onResult(ExecutorResult result) {

    }

    @Override
    public ProjectVariant getVariant() {
        return ProjectVariant.DEBUG;
    }

    @Override
    public Project getProject() {
        return project;
    }

    @Override
    public String getTaskId() {
        return CleanBuildTask.ID;
    }
}
