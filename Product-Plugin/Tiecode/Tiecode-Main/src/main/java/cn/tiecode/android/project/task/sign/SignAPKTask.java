package cn.tiecode.android.project.task.sign;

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
import com.tiecode.setting.android.AndroidSettingsBuilder;

import org.json.JSONObject;

import java.io.FileInputStream;
import java.io.InputStream;
import java.security.KeyStore;

import cn.tiecode.android.project.task.TiecodeAppTask;
import cn.tiecode.android.project.task.gen.GenAPKTask;
import cn.tiecode.foundation.task.DependOnTasks;

/**
 * APK签名任务
 */
@DependOnTasks({
        GenAPKTask.class
})
public class SignAPKTask extends TiecodeAppTask {

    public final static String ID = "signAPK";
    public final static String NAME = "签名APK(V3)";

    public SignAPKTask(ToolchainService tools) {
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
        if (this.project.configModel.targetSdk >= Build.VERSION_CODES.R) {
            setState(TaskState.PREPARE);
            return;
        }
        if (variant == ProjectVariant.DEBUG) {
            setState(TaskState.NO_SOURCE);
        } else {
            SharedPreferences sharedPreferences = Platform.getSharedPreferences();
            if (sharedPreferences.getBoolean(AndroidSettingsBuilder.KEY_SIGNING_V2_ENABLED, false)) {
                setState(TaskState.PREPARE);
            } else {
                setState(TaskState.UP_TO_DATE);
            }
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        try {
            ApkSigner apkSigner = getTool(Tool.APK_SIGNER);
            SharedPreferences sharedPreferences = Platform.getSharedPreferences();
            KeyStoreParams storeParams;
            JSONObject object = sharedPreferences.getJSONObject(AndroidSettingsBuilder.KEY_SIGNING_CONFIG);
            if (object != null) {
                storeParams = new KeyStoreParams();
                storeParams.type = KeyType.fromValue(object.getInt("type"));
                if (storeParams.type == KeyType.PKCS12) {
                    throw new TaskInterruptError("V2/V3签名不能使用PKCS12签名证书，请更换JKS或X509");
                }
                storeParams.storePath = object.getString("path");
                storeParams.keyAliasOrX509Path = object.getString("alias");
                storeParams.keyPassword = object.getString("pass");
                storeParams.storePassword = object.getString("storePass");

                // 提前验证证书密钥是否正确
                try {
                    KeyStore keyStore = KeyStore.getInstance(storeParams.type.name());
                    try (InputStream is = new FileInputStream(storeParams.storePath)) {
                        keyStore.load(is, storeParams.storePassword.toCharArray());
                        // 验证私钥密码
                        keyStore.getKey(storeParams.keyAliasOrX509Path, storeParams.keyPassword.toCharArray());
                    }
                } catch (Exception e) {
                    throw new TaskInterruptError("证书密钥验证失败！请检查别名和密码是否正确: \n" + e.getMessage() + "\n当前别名：" + storeParams.keyAliasOrX509Path + " 当前密码：" + storeParams.keyPassword);
                }
            } else {
                storeParams = apkSigner.testKey().get().toStoreParams();
            }
            GenAPKTask task = (GenAPKTask) project.getTasks().getTask(GenAPKTask.ID);
            String apkPath = task.getApkFile().getPath();

            apkSigner.signApk(storeParams, apkPath, apkPath);
        } catch (TaskInterruptError e){
            logger.error("签名失败：\n" + e.getMessage());
            throw new TaskInterruptError("证书验证失败");
        } catch (Throwable e) {
            logger.error("签名失败：\n" + e);
            throw new TaskInterruptError(e.getMessage());
        }
    }

}
