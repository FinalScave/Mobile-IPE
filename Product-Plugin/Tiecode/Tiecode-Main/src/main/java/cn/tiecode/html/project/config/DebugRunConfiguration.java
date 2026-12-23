package cn.tiecode.html.project.config;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.component.running.TaskRunConfiguration;
import com.rapid.api.project.task.ExecutorResult;
import com.rapid.api.project.task.Task;

import cn.tiecode.html.project.TiecodeHtmlProject;
import cn.tiecode.html.project.task.compile.HtmlCompileWithTiecodecTask;

public class DebugRunConfiguration extends TaskRunConfiguration {
    private final static String ID = "debug-run";
    private final static String NAME = "调试运行";

    private TiecodeHtmlProject project;

    public DebugRunConfiguration(TiecodeHtmlProject project) {
        this.project = project;
    }

    @Override
    public void onResult(ExecutorResult result) {
        if (result != ExecutorResult.SUCCESS) {
            return;
        }
        Task task = project.getTasks().getTask(HtmlCompileWithTiecodecTask.ID);
        String htmlPath = task.getIntermediatePath("src/index.html");
        runUI(() -> {
            openBrowser(htmlPath);
        });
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
        return HtmlCompileWithTiecodecTask.ID;
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }
}
