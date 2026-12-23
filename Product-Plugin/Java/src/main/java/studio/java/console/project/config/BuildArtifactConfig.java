package studio.java.console.project.config;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.component.running.TaskRunConfiguration;
import com.rapid.api.project.task.ExecutorResult;

import studio.java.R;
import studio.java.base.util.ContextLocal;
import studio.java.console.project.JavaConsoleProject;
import studio.java.console.project.task.build.BuildJvmArtifactTask;

public class BuildArtifactConfig extends TaskRunConfiguration {
    public final static String ID = "java-build-jar";

    private JavaConsoleProject project;

    public BuildArtifactConfig(JavaConsoleProject project) {
        this.project = project;
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return ContextLocal.currentContext().getString(R.string.java_run_build_artifact);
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
        return BuildJvmArtifactTask.ID;
    }
}
