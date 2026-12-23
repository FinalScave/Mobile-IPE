package cn.tiecode.android.project.task.deploy;

import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;

import cn.tiecode.android.project.task.TiecodeAppTask;
import cn.tiecode.android.project.task.gen.GenAPKTask;
import cn.tiecode.api.TiecodeApiKeys;
import cn.tiecode.api.tool.TiecodeSdk;
import cn.tiecode.foundation.task.DependOnTasks;

@DependOnTasks({
        GenAPKTask.class
})
public class DeployToDesignerTask extends TiecodeAppTask {
    public final static String ID = "deployToDesigner";
    private final static String NAME = "部署到设计器";

    public DeployToDesignerTask(ToolchainService tools) {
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
        GenAPKTask task = project.getTasks().getTask(GenAPKTask.class);
        File apkFile = task.getApkFile();
        TiecodeSdk tiecodeSdk = getTool(TiecodeApiKeys.TIECODE_SDK);
        try {
            File androidLayoutDex = tiecodeSdk.androidLayoutDex().get();
            if (androidLayoutDex.exists()) {
                androidLayoutDex.setWritable(true);
            }
            FileUtils.copyFile(apkFile, androidLayoutDex);
        } catch (IOException e) {
            logger.trace(e);
        }
    }
}
