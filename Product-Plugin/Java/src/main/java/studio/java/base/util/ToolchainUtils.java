package studio.java.base.util;

import android.content.Context;

import com.rapid.api.Platform;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.util.android.AssetUtils;
import com.rapid.util.file.FileUtils;
import com.rapid.util.file.StreamUtils;
import com.rapid.util.zip.ZipUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public final class ToolchainUtils {
    private static void unZipSdk(Context context, String sdkPath) throws IOException {
        String assetsPrefix = "toolchain/android/";
        AssetUtils.unZipAssetsFolder(context, assetsPrefix + "android-platforms.zip", sdkPath);
        ZipUtils.unzipFile(sdkPath + File.separator + "android-stubs-src.jar",
                sdkPath + File.separator + "android-stubs-src");
        AssetUtils.unZipAssetsFolder(context, assetsPrefix + "proguard-rules.zip", sdkPath);
        File pk8File = new File(sdkPath + File.separator + "testkey.pk8");
        File x509File = new File(sdkPath + File.separator + "testkey.x509");
        AssetUtils.copyAsset(context, assetsPrefix + "key/testkey.pk8", pk8File);
        AssetUtils.copyAsset(context, assetsPrefix + "key/testkey.x509", x509File);
    }


    public static void checkToolChains(Context context) throws IOException, JSONException {
        String resDirPath = Platform.getSystemPath().getPublicPath(PublicPath.RESOURCES);
        File sdkDir = new File(resDirPath, "Android/Sdk/android-33");
        if (!sdkDir.exists()) {
            sdkDir.mkdirs();
        }
        String sdkPath = sdkDir.getAbsolutePath();
        String versionJsonPath = "toolchain/android/version.json";
        File localVersionFile = new File(sdkDir, "version.json");
        if (!localVersionFile.exists()) { //版本文件不存在则直接解压
            unZipSdk(context, sdkPath);
            AssetUtils.copyAsset(context, versionJsonPath, localVersionFile);
        } else {
            //比对版本
            //本地版本
            String text = FileUtils.readFile(localVersionFile);
            JSONObject localObj = new JSONObject(text);
            int localVersion = localObj.optInt("version", 11);
            //assets版本
            InputStream stream = context.getAssets().open(versionJsonPath);
            text = StreamUtils.readStream(stream);
            JSONObject assetObj = new JSONObject(text);
            int assetVersion = assetObj.optInt("version", 11);

            if (assetVersion > localVersion) {
                unZipSdk(context, sdkPath);
                AssetUtils.copyAsset(context, versionJsonPath, localVersionFile);
            }
        }
    }

    public static void init(Context context) {
        /*
        String resDirPath = Platform.getSystemPath().getPublicPath(PublicPath.RESOURCES);
        File sdkDir = new File(resDirPath, "Android/Sdk/android-30");
        String sdkPath = sdkDir.getPath();
        String libPath = context.getApplicationInfo().nativeLibraryDir;
        AndroidToolchain.aaptPath = (libPath + File.separator + "libaapt.so");
        AndroidToolchain.aapt2Path = (libPath + File.separator + "libaapt2.so");
        AndroidToolchain.aidlPath = (libPath + File.separator + "libaidl.so");
        AndroidToolchain.zipAlignPath = (libPath + File.separator + "libzipalign.so");
        AndroidToolchain.androidJarPath = (sdkPath + File.separator + "android.jar");
        AndroidToolchain.javaJarPath = (sdkPath + File.separator + "java.jar");
        AndroidToolchain.lambdaCorePath = (sdkPath + File.separator + "core-lambda-stubs.jar");
        AndroidToolchain.proguardRulePath = (sdkPath);
        AndroidToolchain.frameworkPath = (sdkPath + File.separator + "framework.aidl");
        AndroidToolchain.testPK8Path = (sdkPath + File.separator + "testkey.pk8");
        AndroidToolchain.testX509Path = (sdkPath + File.separator + "testkey.x509");
         */
    }
}
