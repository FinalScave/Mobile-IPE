package studio.java.console.project.config;

import com.qiplat.open.ui.widget.dialog.QiBottomListDialog;
import com.rapid.api.project.BaseProject;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.ExecutorResult;
import com.rapid.api.project.task.Task;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.List;

import studio.java.R;
import studio.java.base.util.ContextLocal;
import studio.java.console.project.JavaConsoleProject;
import studio.java.console.project.task.build.BuildDalvikArtifactTask;

public class RunInConsoleConfig extends JavaRunConfig {
    public final static String ID = "java-debug-build-run";

    private JavaConsoleProject project;

    public RunInConsoleConfig(JavaConsoleProject rootProject) {
        super(rootProject);
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return ContextLocal.currentContext().getString(R.string.java_run_debug);
    }

    @Override
    public void prepare(ReadyPresentation presentation) {
        List<JavaConsoleProject> javaModules = getJavaModules();
        if (javaModules.size() == 1) {
            this.project = javaModules.get(0);
            presentation.ready(true);
        } else {
            QiBottomListDialog dialog = QiBottomListDialog.make(getActivity());
            dialog.setTitle(ContextLocal.currentContext().getString(R.string.java_run_select_module));
            dialog.setContentItems(javaModules, BaseProject::getName, (parent, view, position, id) -> {
                this.project = javaModules.get(position);
                presentation.ready(true);
                dialog.dismiss();
            });
        }
    }

    @Override
    public void onResult(ExecutorResult result) {
        if (result == ExecutorResult.SUCCESS) {
            runUI(() -> {
                Task task = project.getTasks().getTask(BuildDalvikArtifactTask.ID);
                String path = task.getIntermediatePath(BuildDalvikArtifactTask.ARTIFACT_NAME);
                chooseLaunchClass(path);
            });
        }
    }

    private void chooseLaunchClass(String jarPath) {
        if (project.configModel.launchClasses.size() == 1) {
            runClass(jarPath, project.configModel.launchClasses.get(0));
        } else {
            QiBottomListDialog dialog = QiBottomListDialog.make(getActivity());
            dialog.setTitle(ContextLocal.currentContext().getString(R.string.java_run_select_main_class));
            dialog.setContentItems(project.configModel.launchClasses, (parent, view, position, id) -> {
                runClass(jarPath, project.configModel.launchClasses.get(position));
                dialog.dismiss();
            });
        }
    }

    private void runClass(String jarPath, String className) {
        File to = new File(getActivity().getExternalCacheDir(), "run.jar");
        try {
            if (to.exists()) {
                FileUtils.delete(to);
            }
            FileUtils.copyFile(jarPath, to.getAbsolutePath());
            to.setReadOnly();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        openConsole("dalvikvm -cp " + to.getAbsolutePath() + " " + className);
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
        return BuildDalvikArtifactTask.ID;
    }
}
