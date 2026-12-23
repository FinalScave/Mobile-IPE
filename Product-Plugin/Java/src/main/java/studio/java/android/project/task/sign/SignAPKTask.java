package studio.java.android.project.task.sign;

import com.rapid.api.Platform;
import com.rapid.api.framework.ServiceKeys;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.signer.ApkSigner;
import com.rapid.api.project.toolchain.android.signer.KeyType;
import com.rapid.framework.data.SharedPreferences;
import com.rapid.api.project.toolchain.android.signer.KeyStoreParams;

import org.json.JSONObject;

import java.io.FileInputStream;
import java.io.InputStream;
import java.security.KeyStore;

import studio.java.android.project.task.AndroidTask;
import studio.java.setting.JavaSeriesSettingsBuilder;

/**
 * APK签名任务
 */
public class SignAPKTask extends AndroidTask {
    public final static String ID = "signApkV3";
    public final static String NAME = "签名APK(V3)";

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
        try {
            ApkSigner signer = Platform.getService(ServiceKeys.TOOLCHAIN).getTool(Tool.APK_SIGNER);
            KeyStoreParams storeParams;
            SharedPreferences sharedPreferences = Platform.getSharedPreferences();
            JSONObject object = sharedPreferences.getJSONObject(JavaSeriesSettingsBuilder.KEY);
            if (object != null) {
                storeParams = new KeyStoreParams();
                storeParams.type = KeyType.fromValue(object.getInt("type"));
                if (storeParams.type == KeyType.PKCS12) {
                    throw new RuntimeException("V2签名不能使用PKCS12签名证书，请更换JKS或PK8");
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
                storeParams = signer.testKey().get().toStoreParams();
            }
            String apkPath = getOutputPath(project.getName() + ".apk");
            signer.signApk(storeParams, apkPath, apkPath);
            // String apkPath = getAppModule().getVariantFile(CompilePathKey.OUTPUT_DIR) + "/" + getAppModule().getName() + ".apk";
            // APKSigner signer = new APKSigner(storeParams, apkPath, apkPath);
            // signer.sign();
        } catch (TaskInterruptError e){
            logger.error("签名失败：\n" + e.getMessage());
            throw new TaskInterruptError("证书验证失败");
        } catch (Throwable e) {
            logger.error("签名失败：\n" + e);
            throw new TaskInterruptError("Sign apk failed");
        }
    }

}
