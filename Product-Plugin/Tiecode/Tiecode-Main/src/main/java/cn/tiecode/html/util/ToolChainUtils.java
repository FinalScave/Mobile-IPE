package cn.tiecode.html.util;

import android.content.Context;

import com.rapid.api.Platform;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.util.android.AssetUtils;
import com.rapid.util.file.FileUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;

import cn.tiecode.html.project.TiecodeHtmlProject;

public class ToolChainUtils {

    private static boolean toolChainAvailable = false;

    /**
     * 判断工具链是否已加载成功
     * @return 返回工具链是否已加载成功
     */
    public static boolean hasToolChains() {
        return toolChainAvailable;
    }

    /**
     * 检测jquery是否更新
     * @param context 上下文
     */
    public static void checkToolChains(Context context) throws IOException, JSONException {
        String resPath = Platform.getSystemPath().getPublicPath(PublicPath.RESOURCES);
        File platformDir = new File(resPath, TiecodeHtmlProject.SDK_INSTALL_DIR);
        String unzipPath = platformDir.getAbsolutePath();
        String versionFileName = "version-webpage.json";
        File versionFile = new File(platformDir, versionFileName);
        String prefix = "tiecode-toolchain/webpage/";
        toolChainAvailable = true;
        //如果version.json文件存在，则根据现有记录版本号检测更新，不存在则解压全部
        if (versionFile.exists()) {
            boolean flag = false;
            String text = FileUtils.readFile(versionFile);
            String text2 = AssetUtils.readAsset(context, prefix + versionFileName);
            JSONObject object = new JSONObject(text);
            JSONObject object2 = new JSONObject(text2);
            int version_jquery_local = object.getInt("version-jquery");
            int version_jquery_assets = object2.getInt("version-jquery");
            if (version_jquery_assets > version_jquery_local) {
                File jqueryFile = new File(unzipPath + File.separator + "jquery.min.js");
                AssetUtils.copyAsset(context, prefix + "jquery.min.js", jqueryFile);
                flag = true;
            }
            if (flag) {
                AssetUtils.copyAsset(context, prefix + versionFileName, versionFile);
            }
        } else {
            File jqueryFile = new File(unzipPath + File.separator + "jquery.min.js");
            AssetUtils.copyAsset(context, prefix + "jquery.min.js", jqueryFile);
            AssetUtils.copyAsset(context, prefix + versionFileName, versionFile);
        }
    }
}
