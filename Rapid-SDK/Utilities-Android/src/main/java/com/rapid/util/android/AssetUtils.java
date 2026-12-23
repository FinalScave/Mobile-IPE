package com.rapid.util.android;

import android.content.Context;

import com.rapid.util.file.FileUtils;
import com.rapid.util.file.StreamUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * 资产文件操作工具类
 *
 * @author Scave
 */
public class AssetUtils {

    /**
     * 复制assets中的单个资源文件
     *
     * @param context 当前所处上下文环境
     * @param name    文件名称
     * @param outFile 输出文件
     */
    @SuppressWarnings("ResultOfMethodCallIgnored")
    public static void copyAsset(Context context, String name, File outFile) {
        try {
            if (!outFile.exists()) {
                outFile.createNewFile();
            }
            StreamUtils.copyStream(context.getAssets().open(name), new FileOutputStream(outFile));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 读取assets中单个文件
     *
     * @param context  当前所处上下文环境
     * @param filename 文件名
     */
    public static String readAsset(Context context, String filename) throws IOException {
        InputStream inputstream = context.getAssets().open(filename);
        String text = StreamUtils.readStream(inputstream);
        return text;
    }

    /**
     * 将assets资源中指定zip解压到指定目录
     *
     * @param context       上下文环境
     * @param zipFileString zip文件名
     * @param outPathString 欲解压到文件夹
     * @throws IOException IO异常
     */
    @SuppressWarnings("ResultOfMethodCallIgnored")
    public static void unZipAssetsFolder(Context context, String zipFileString, String outPathString) throws IOException {
        ZipInputStream inZip = new ZipInputStream(context.getAssets().open(zipFileString));
        ZipEntry zipEntry;
        String szName = "";
        while ((zipEntry = inZip.getNextEntry()) != null) {
            szName = zipEntry.getName();
            if (zipEntry.isDirectory()) {
                szName = szName.substring(0, szName.length() - 1);
                File folder = new File(outPathString + File.separator + szName);
                folder.mkdirs();
            } else {
                File file = new File(outPathString + File.separator + szName);
                FileUtils.ensureParentDir(file);
                if (!file.exists()) {
                    file.createNewFile();
                }
                FileOutputStream out = new FileOutputStream(file);
                int len;
                byte[] buffer = new byte[1024];
                while ((len = inZip.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                    out.flush();
                }
                out.close();
            }
        }
        inZip.close();
    }

    /**
     * 解压assets压缩包中的单个文件
     *
     * @param context         上下文
     * @param zipFileName     zip文件名
     * @param destZipFileName 欲解压文件名
     * @param outFile         欲解压到文件
     */
    @SuppressWarnings("ResultOfMethodCallIgnored")
    public static void unZipAssetsSingleFile(Context context, String zipFileName, String destZipFileName, File outFile) throws IOException {
        ZipInputStream inZip = new ZipInputStream(context.getAssets().open(zipFileName));
        ZipEntry zipEntry;
        while ((zipEntry = inZip.getNextEntry()) != null) {
            if (!zipEntry.isDirectory()) {
                FileUtils.ensureParentDir(outFile);
                if (!outFile.exists()) {
                    outFile.createNewFile();
                }
                if (zipEntry.getName().equals(destZipFileName)) {
                    FileOutputStream out = new FileOutputStream(outFile);
                    int len;
                    byte[] buffer = new byte[1024];
                    while ((len = inZip.read(buffer)) != -1) {
                        out.write(buffer, 0, len);
                        out.flush();
                    }
                    out.close();
                    break;
                }
            }
        }
        inZip.close();
    }
}
