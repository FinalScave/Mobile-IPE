package cn.tiecode.android.util;

import android.content.Context;
import android.system.ErrnoException;
import android.system.Os;

import com.rapid.util.android.AssetUtils;
import com.rapid.util.android.EnvUtils;
import com.rapid.util.file.FileUtils;
import com.rapid.util.android.SAFUtils;
import com.rapid.framework.BackgroundTask;

import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;

/**
 * NDK安装器
 * @author Scave
 */
public final class NDKInstaller {
    private static final String NDK_ENV_DIR = "ndk";
    private static final String INSTALLED = ".installed";

    public static File getInstallDir(Context context) {
        return EnvUtils.getEnvironmentDir(context, NDK_ENV_DIR);
    }

    private static File getInstalledFile(Context context) {
        return new File(getInstallDir(context), INSTALLED);
    }

    public static boolean isNDKInstalled(Context context) {
        return getInstalledFile(context).exists();
    }
    /**
     * 卸载已安装NDK
     * @param context 上下文
     */
    public static void uninstallNDK(Context context, OnNDKUninstallListener listener) {
        BackgroundTask.getInstance().execute(() -> {
            FileUtils.delete(getInstallDir(context));
            listener.onFinish();
        });
    }

    /**
     * 安装NDK
     * @param context 上下文
     * @param ndkPath NDK工具链包路径
     */
    public static void installNDK(Context context, String ndkPath,
                                          OnNDKInstallListener listener) {
        BackgroundTask.getInstance().execute(() -> {
            try {
                installNDKInternal(context, ndkPath, listener);
                listener.onSuccess();
            } catch (IOException e) {
                e.printStackTrace();
                listener.onFailure(e);
            }
        });
    }

    private static void installNDKInternal(Context context, String ndkPath,
                                          OnNDKInstallListener listener) throws IOException {
        InputStream input = SAFUtils.getInputForPath(context, ndkPath);
        GZIPInputStream gzipInput = new GZIPInputStream(input);
        try (input; gzipInput; TarArchiveInputStream tarInput = new TarArchiveInputStream(gzipInput)) {
            File installDir = getInstallDir(context);
            installDir.mkdirs();
            byte[] bytes = new byte[4096];
            TarArchiveEntry entry;
            while ((entry = tarInput.getNextTarEntry()) != null) {
                listener.onNext(entry.getName());
                File file = new File(installDir, entry.getName());
                if (entry.isDirectory()) {
                    file.mkdirs();
                } else if (entry.isLink()) {
                    try {
                        Os.link(entry.getLinkName(), file.getAbsolutePath());
                    } catch (ErrnoException e) {
                        e.printStackTrace();
                    }
                } else if (entry.isSymbolicLink()) {
                    try {
                        Os.symlink(entry.getLinkName(), file.getAbsolutePath());
                    } catch (ErrnoException e) {
                        e.printStackTrace();
                    }
                } else {
                    FileOutputStream outputStream = new FileOutputStream(file);
                    int len;
                    while ((len = tarInput.read(bytes)) > 0) {
                        outputStream.write(bytes, 0, len);
                    }
                    outputStream.close();
                    if ((entry.getMode() & 0x124) > 0) {
                        file.setExecutable(true);
                    }
                }
            }
            String filename = "tiecode-toolchain/android/gcc-asm-headers.zip";
            listener.onNext(filename);
            unZipASMHeaders(context, filename);
            getInstalledFile(context).createNewFile();
        }
    }

    /**
     * 解压导出汇编所必需头文件
     * @param context 当前安卓环境
     * @param fileName assets资源文件名
     */
    public static void unZipASMHeaders(Context context, String fileName) throws IOException {
        File includeDir = new File(getInstallDir(context), "android-ndk-aide/sysroot/usr/include");
        AssetUtils.unZipAssetsFolder(context, fileName, includeDir.getPath());
    }

    public interface OnNDKInstallListener {
        void onNext(String entryName);
        void onSuccess();
        void onFailure(Throwable error);
    }

    public interface OnNDKUninstallListener {
        void onFinish();
    }
}
