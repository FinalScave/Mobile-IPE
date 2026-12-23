package cn.tiecode.foundation.tool;

import android.content.Context;

import com.rapid.api.Platform;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.project.Project;
import com.rapid.framework.data.Property;
import com.rapid.util.android.AssetUtils;
import com.rapid.util.file.FileUtils;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.api.PublicPathExt;
import cn.tiecode.api.tool.TiecodeSdk;
import cn.tiecode.compiler.component.TCTargetPlatform;
import cn.tiecode.foundation.project.TieLibrary;
import cn.tiecode.foundation.project.TiecodeProject;
import cn.tiecode.html.project.TiecodeHtmlProject;

public class TiecodeSdkImpl implements TiecodeSdk {
    private final static String VERSION_ANDROID = "4.7.0-beta2";
    private final static String VERSION_HTML = "4.7.0-beta2";
    private final static String ASSET_ANDROID_LAYOUT_DEX = "tiecode-toolchain/android/android-layout.lpk";
    private boolean isAndroidInstalled, isAndroidLayoutDexInstalled, isWebpageInstalled;
    private Property<File> androidLayoutDex = new Property<>(getAndroidLayoutDexFile());

    @Override
    public boolean isInstalled(Context context) {
        File androidBaseLibDir = getAndroidBaseLibDir();
        File webpageBaseLibDir = getHtmlBaseLibDir();
        isAndroidInstalled = androidBaseLibDir.exists();
        isAndroidLayoutDexInstalled = isFileInstalled(context, ASSET_ANDROID_LAYOUT_DEX, getAndroidLayoutDexFile());
        isWebpageInstalled = webpageBaseLibDir.exists();
        try {
            TieLibrary library = TieLibrary.readFromDir(androidBaseLibDir);
            isAndroidInstalled = isAndroidInstalled && VERSION_ANDROID.equals(library.version);
        } catch (Exception ignore) {
        }
        try {
            TieLibrary library = TieLibrary.readFromDir(webpageBaseLibDir);
            isWebpageInstalled = isWebpageInstalled && VERSION_HTML.equals(library.version);
        } catch (Exception ignore) {
        }
        return isAndroidInstalled && isAndroidLayoutDexInstalled && isWebpageInstalled;
    }

    @Override
    public void install(Context context) throws IOException {
        if (!isAndroidInstalled) {
            File androidBaseLibDir = getAndroidBaseLibDir();
            FileUtils.delete(androidBaseLibDir);
            AssetUtils.unZipAssetsFolder(context, "tiecode-toolchain/android/安卓基本库.tlb",
                    androidBaseLibDir.getPath());
        }
        if (!isAndroidLayoutDexInstalled) {
            TiecodeAssetInstaller installer = new TiecodeAssetInstaller(context);
            installer.installFile(ASSET_ANDROID_LAYOUT_DEX, getAndroidLayoutDexFile());
        }
        if (!isWebpageInstalled) {
            File webpageBaseLibDir = getHtmlBaseLibDir();
            FileUtils.delete(webpageBaseLibDir);
            AssetUtils.unZipAssetsFolder(context, "tiecode-toolchain/webpage/网页基本库.tlb",
                    webpageBaseLibDir.getPath());
        }
    }

    @Override
    public File getAndroidBaseLibDir() {
        return getLibInstallDir("Android" + File.separator + TiecodeAppProject.BASE_LIB_NAME);
    }

    @Override
    public Property<File> androidLayoutDex() {
        return androidLayoutDex;
    }

    @Override
    public File getHtmlBaseLibDir() {
        return getLibInstallDir("Html" + File.separator + TiecodeHtmlProject.BASE_LIB_NAME);
    }

    @Override
    public void checkProjectBaseLib(Project arg) throws IOException, JSONException {
        if (!(arg instanceof TiecodeProject)) {
            return;
        }
        TiecodeProject project = (TiecodeProject) arg;
        String systemLibVersion = VERSION_ANDROID;
        File systemBaseLibDir = getAndroidBaseLibDir();
        if (project.getPlatform() == TCTargetPlatform.HTML) {
            systemLibVersion = VERSION_HTML;
            systemBaseLibDir = getHtmlBaseLibDir();
        }
        File baseLibDir = project.getBaseLibDir();
        if (!baseLibDir.exists()) {
            FileUtils.copyDir(systemBaseLibDir, baseLibDir);
        } else {
            TieLibrary library = TieLibrary.readFromDir(baseLibDir);
            if (!systemLibVersion.equals(library.version)) {
                FileUtils.delete(baseLibDir);
                FileUtils.copyDir(systemBaseLibDir, baseLibDir);
            }
        }
    }

    private File getLibInstallDir(String platform) {
        String resourcePath = Platform.getSystemPath().getPublicPath(PublicPathExt.LIBS);
        return new File(resourcePath, "Tiecode" + File.separator + platform);
    }

    private File getToolInstallDir() {
        String resourcePath = Platform.getSystemPath().getPublicPath(PublicPath.RESOURCES);
        return new File(resourcePath, "Tiecode" + File.separator + "Tools");
    }

    private File getAndroidLayoutDexFile() {
        return new File(getToolInstallDir(), "android-layout.lpk");
    }

    private boolean isFileInstalled(Context context, String assetPath, File targetFile) {
        try {
            TiecodeAssetInstaller installer = new TiecodeAssetInstaller(context);
            return installer.isFileInstalled(assetPath, targetFile);
        } catch (Exception ignore) {
            return false;
        }
    }
}
