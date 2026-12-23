package cn.tiecode.foundation.task;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.util.android.LocaleUtils;
import com.rapid.util.file.FileUtils;

import java.io.File;

import cn.tiecode.foundation.project.TiecodeProject;

/**
 * 清理缓存任务
 *
 * @author Scave
 */
public class CleanTask extends TiecodeTask<TiecodeProject> {
    private final static String ID = "cleanCache";
    private final static String NAME = LocaleUtils.isChinese() ? "清理缓存" : "Clean Cache";

    public CleanTask(ToolchainService tools) {
        super(tools);
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public void execute() throws TaskInterruptError {
        File buildDir = project.getChildFile(TiecodeProject.BUILD_DIR_NAME);
        FileUtils.delete(buildDir);
    }

}
