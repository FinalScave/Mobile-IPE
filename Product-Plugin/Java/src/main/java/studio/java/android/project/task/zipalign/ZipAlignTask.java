package studio.java.android.project.task.zipalign;

import com.rapid.api.Platform;
import com.rapid.api.framework.ServiceKeys;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.zipalign.ZipAlignParams;
import com.rapid.api.project.toolchain.android.zipalign.Zipalign;

import java.util.ArrayList;
import java.util.List;

import studio.java.android.project.task.AndroidTask;

/**
 * APK对齐优化任务
 */
public class ZipAlignTask extends AndroidTask {
    public final static String ID = "zipAlign";
    public final static String NAME = "APK对齐优化";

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
        Zipalign zipalign = Platform.getService(ServiceKeys.TOOLCHAIN).getTool(Tool.ZIPALIGN);
        ZipAlignParams params = new ZipAlignParams();

        params.alignByteLength = "4";
        params.inputApkPath = getOutputPath(project.getName() + ".apk");
        params.outputApkPath = getOutputPath(project.getName() + "_aligned.apk");

        zipalign.alignApk(params, (logLevel, line) -> {
            switch (logLevel) {
                case INFO:
                    logger.info(line);
                    break;
                case WARNING:
                    logger.warning(line);
                    break;
                default:
                    logger.error(line);
                    break;
            }
        });
        //commands.add(getAppModule().getVariantFile(CompilePathKey.OUTPUT_DIR) + "/" + getAppModule().getName() + ".apk");
        //commands.add(getAppModule().getVariantFile(CompilePathKey.OUTPUT_DIR) + "/" + getAppModule().getName() + "_aligned.apk");
    }
}
