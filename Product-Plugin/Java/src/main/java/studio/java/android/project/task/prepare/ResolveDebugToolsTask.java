package studio.java.android.project.task.prepare;

import android.content.Context;

import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.logging.Logger;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import studio.java.android.project.task.AndroidTask;
import studio.java.base.util.ContextLocal;

public class ResolveDebugToolsTask extends AndroidTask {
    public final static String ID = "resolveDebugTools";
    public final static String NAME = "检查调试工具";

    public final static String TOOL_NAME = "qiplat-debug-tools.jar";
    private File debugJarFile;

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
        if (variant.isRelease()) {
            setState(TaskState.NO_SOURCE);
            return;
        }
        this.debugJarFile = new File(getIntermediatePath(TOOL_NAME));
        if (debugJarFile.exists()) {
            setState(TaskState.UP_TO_DATE);
        } else {
            setState(TaskState.PREPARE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        Context context = ContextLocal.currentContext();
        try {
            InputStream stream = context.getAssets().open("toolchains/android/debug-tools.jar");
            FileUtils.copyFile(stream, debugJarFile, true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public File getDebugJarFile() {
        return debugJarFile;
    }
}
