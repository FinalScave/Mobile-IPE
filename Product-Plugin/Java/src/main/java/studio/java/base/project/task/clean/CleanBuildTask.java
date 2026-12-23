package studio.java.base.project.task.clean;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.BaseTask;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Logger;
import com.rapid.util.file.FileUtils;
import java.io.File;

import studio.java.R;
import studio.java.api.project.JavaProject;
import studio.java.base.util.ContextLocal;

public class CleanBuildTask extends BaseTask {
    public final static String ID = "cleanBuildCache";
    private JavaProject project;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return ContextLocal.currentContext().getString(R.string.run_clean);
    }

    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
        this.project = (JavaProject) project;
        this.logger = logger;
    }

    @Override
    public void execute() throws TaskInterruptError {
        project.accept(project -> {
            deleteBuildDir(project);
        });
        logger.info(
                ContextLocal.currentContext().getString(R.string.run_clean_finished));
    }

    private void deleteBuildDir(JavaProject project) {
        File buildDir = project.getBuildDir();
        logger.info(
                ContextLocal.currentContext().getString(R.string.run_cleaning_target, buildDir.getPath()));
        FileUtils.delete(buildDir);
    }

}
