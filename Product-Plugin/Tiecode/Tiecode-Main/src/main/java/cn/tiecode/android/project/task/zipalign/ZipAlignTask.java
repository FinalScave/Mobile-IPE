package cn.tiecode.android.project.task.zipalign;

import android.os.Build;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.signer.ApkSigner;
import com.rapid.api.project.toolchain.android.signer.KeyStoreParams;
import com.rapid.api.project.toolchain.android.signer.KeyType;
import com.rapid.framework.data.SharedPreferences;
import com.rapid.util.file.FileUtils;
import com.tiecode.setting.android.AndroidSettingsBuilder;

import org.json.JSONObject;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import cn.tiecode.android.project.task.TiecodeAppTask;
import cn.tiecode.android.project.task.gen.GenAPKTask;
import cn.tiecode.android.project.task.sign.SignAPKTask;
import cn.tiecode.foundation.task.DependOnTasks;

/**
 * APK对齐优化任务
 */
@DependOnTasks({
        GenAPKTask.class,
        SignAPKTask.class
})
public class ZipAlignTask extends TiecodeAppTask {
    public final static String ID = "apkAlign";
    public final static String NAME = "APK对齐优化";

    public ZipAlignTask(ToolchainService tools) {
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
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
        if (this.project.configModel.targetSdk < Build.VERSION_CODES.R && variant == ProjectVariant.DEBUG) {
            setState(TaskState.NO_SOURCE);
        } else {
            setState(TaskState.PREPARE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        GenAPKTask task = (GenAPKTask) project.getTasks().getTask(GenAPKTask.ID);
        File apkFile = task.getApkFile();
        File alignedApkFile = new File(apkFile.getParentFile(), apkFile.getName() + "_aligned");
        if (alignedApkFile.exists()) {
            alignedApkFile.delete();
        }
        List<String> zipalignCommands = Arrays.asList("4", apkFile.getPath(), alignedApkFile.getPath());
        int exitCode = getTool(Tool.ZIPALIGN).execute(zipalignCommands, (level, line) -> {
            logger.info(line);
        });
        if (exitCode == 0) {
            FileUtils.delete(apkFile);
            alignedApkFile.renameTo(apkFile);
        } else {
            throw new RuntimeException("APK对齐失败");
        }
        //如果使用了V2或V3签名，则对齐后需要重新签名；若是targetSDK 30+ 也需要重新签名
        SharedPreferences sharedPreferences = Platform.getSharedPreferences();
        if (this.project.configModel.targetSdk >= 30 || sharedPreferences.getBoolean(AndroidSettingsBuilder.KEY_SIGNING_V2_ENABLED, false)) {
            JSONObject keyConfig = sharedPreferences.getJSONObject(AndroidSettingsBuilder.KEY_SIGNING_CONFIG);
            reSign(apkFile.getPath(), keyConfig);
        }
    }

    private void reSign(String apkPath, JSONObject keyConfig) {
        try {
            ApkSigner apkSigner = tools.getTool(Tool.APK_SIGNER);
            KeyStoreParams storeParams;
            if (keyConfig != null) {
                storeParams = new KeyStoreParams();
                storeParams.type = KeyType.fromValue(keyConfig.getInt("type"));
                if (storeParams.type == KeyType.PKCS12) {
                    throw new RuntimeException("V2/V3签名不能使用PKCS12签名证书，请更换JKS或X509");
                }
                storeParams.storePath = keyConfig.getString("path");
                storeParams.keyAliasOrX509Path = keyConfig.getString("alias");
                storeParams.keyPassword = keyConfig.getString("pass");
                storeParams.storePassword = keyConfig.getString("storePass");
            } else {
                storeParams = apkSigner.testKey().get().toStoreParams();
            }
            apkSigner.signApk(storeParams, apkPath, apkPath);
        } catch (Throwable e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
}
