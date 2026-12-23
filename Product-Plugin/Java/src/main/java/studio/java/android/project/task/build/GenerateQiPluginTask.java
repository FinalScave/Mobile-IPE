package studio.java.android.project.task.build;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Logger;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;

import studio.java.android.project.task.AndroidTask;

/**
 * 生成APK任务
 */
public class GenerateQiPluginTask extends AndroidTask {
    public final static String ID = "generateQiPlugin";
    public final static String NAME = "生成QS插件";
    public final static String PLUGIN_SUFFIX = "rmx";

    private File pluginOutputFile;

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
        String qpkPah = getOutputPath(project.getName() + "." + PLUGIN_SUFFIX);
        this.pluginOutputFile = new File(qpkPah);
        if (!pluginOutputFile.exists()) {
            setState(TaskState.PREPARE);
            return;
        }
        Task task = this.project.getTasks().getTask(GenerateAPKTask.ID);
        if (task.getState() == TaskState.UP_TO_DATE) {
            setState(TaskState.UP_TO_DATE);
        } else {
            setState(TaskState.PREPARE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        Task task = project.getTasks().getTask(GenerateAPKTask.ID);
        String apkPath = task.getOutputPath(project.getName() + ".apk");
        try {
            FileUtils.copyFile(new File(apkPath), pluginOutputFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public File getPluginOutputFile() {
        return pluginOutputFile;
    }
}
