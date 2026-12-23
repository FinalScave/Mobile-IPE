package com.rapid.util.android;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.ArrayMap;

import androidx.core.content.FileProvider;

import com.rapid.util.file.FileUtils;
import com.rapid.util.file.StreamUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;

import rikka.shizuku.Shizuku;

/**
 * 涉及到Provider的操作工具类
 *
 * @author Scave
 */
public class ContentUtils {

    //使用ArrayMap节省内存
    private final static ArrayMap<String, String> fileTypes = new ArrayMap<>();
    private final static File tmpDir = new File("/data/local/tmp/ipe");
    @SuppressLint("StaticFieldLeak")
    private static ShizukuUtils shizukuUtils = null;

    //初始化ArrayMap
    static {
        fileTypes.put("3gp", "video/3gpp");
        fileTypes.put("apk", "application/vnd.android.package-archive");
        fileTypes.put("asf", "video/x-ms-asf");
        fileTypes.put("avi", "video/x-msvideo");
        fileTypes.put("bmp", "/bmp");
        fileTypes.put("conf", "text/plain");
        fileTypes.put("doc", "application/msword");
        fileTypes.put("gif", "/gif");
        fileTypes.put("gtar", "application/x-gtar");
        fileTypes.put("gz", "application/x-gzip");
        fileTypes.put("htm", "text/html");
        fileTypes.put("html", "text/html");
        fileTypes.put("jpeg", "/jpeg");
        fileTypes.put("jpg", "/jpeg");
        fileTypes.put("log", "text/plain");
        fileTypes.put("m3u", "audio/x-mpegurl");
        fileTypes.put("m4a", "audio/mp4a-latm");
        fileTypes.put("m4b", "audio/mp4a-latm");
        fileTypes.put("m4p", "audio/mp4a-latm");
        fileTypes.put("m4u", "video/vnd.mpegurl");
        fileTypes.put("m4v", "video/x-m4v");
        fileTypes.put("mov", "video/quicktime");
        fileTypes.put("mp2", "audio/x-mpeg");
        fileTypes.put("mp3", "audio/x-mpeg");
        fileTypes.put("mp4", "video/mp4");
        fileTypes.put("mpc", "application/vnd.mpohun.certificate");
        fileTypes.put("mpe", "video/mpeg");
        fileTypes.put("mpeg", "video/mpeg");
        fileTypes.put("mpg", "video/mpeg");
        fileTypes.put("mpg4", "video/mp4");
        fileTypes.put("mpga", "audio/mpeg");
        fileTypes.put("msg", "application/vnd.ms-outlook");
        fileTypes.put("ogg", "audio/ogg");
        fileTypes.put("pdf", "application/pdf");
        fileTypes.put("png", "/png");
        fileTypes.put("pps", "application/vnd.ms-powerpoint");
        fileTypes.put("ppt", "application/vnd.ms-powerpoint");
        fileTypes.put("prop", "text/plain");
        fileTypes.put("rar", "application/x-rar-compressed");
        fileTypes.put("rc", "text/plain");
        fileTypes.put("rmvb", "audio/x-pn-realaudio");
        fileTypes.put("rtf", "application/rtf");
        fileTypes.put("sh", "text/plain");
        fileTypes.put("tar", "application/x-tar");
        fileTypes.put("tgz", "application/x-compressed");
        fileTypes.put("wav", "audio/x-wav");
        fileTypes.put("wma", "audio/x-ms-wma");
        fileTypes.put("wmv", "audio/x-ms-wmv");
        fileTypes.put("wps", "application/vnd.ms-works");
        fileTypes.put("z", "application/x-compress");
        fileTypes.put("zip", "application/zip");
    }

    /**
     * 分享文件
     *
     * @param context 上下文
     * @param path    欲分享的文件路径
     */
    public static void shareFile(Context context, String path) {
        shareFile(context, path, "分享文件");
    }

    /**
     * 分享文件
     *
     * @param context     上下文
     * @param path        欲分享的文件路径
     * @param description 描述
     */
    public static void shareFile(Context context, String path, String description) {
        shareFile(context, new File(path), description);
    }

    /**
     * 分享文件
     *
     * @param context     上下文
     * @param file        欲分享的文件
     * @param description 描述
     */
    public static void shareFile(Context context, File file, String description) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("*/*");
        Uri uri;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            uri = FileProvider.getUriForFile(context, ContentUtils.getProviderPackageName(context), file);
        } else {
            uri = Uri.fromFile(file);
        }
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.putExtra(Intent.EXTRA_SUBJECT, "分享到");
        intent.putExtra(Intent.EXTRA_TEXT, description);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(Intent.createChooser(intent, "分享到"));
    }

    /**
     * 分享文本
     *
     * @param context 当前所处上下文环境
     * @param text    欲分享文本
     */
    public static void shareText(Context context, String text) {
        Intent intent = new Intent();
        intent.setAction(Intent.ACTION_SEND);
        intent.putExtra(Intent.EXTRA_TEXT, text);
        intent.setType("text/plain");
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    @SuppressLint("PackageManagerGetSignatures")
    public static String getSignature(Context context) {
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(
                    context.getPackageName(), PackageManager.GET_SIGNATURES);
            Signature[] signatures = packageInfo.signatures;
            return signatures[0].toCharsString();
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static int getVersionCode(Context context) {
        PackageManager manager = context.getPackageManager();
        int code = 0;
        try {
            PackageInfo info = manager.getPackageInfo(context.getPackageName(), 0);
            code = info.versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return code;
    }

    public static String getProviderPackageName(Context context) {
        return context.getPackageName() + ".fileprovider";
    }

    public static void openBrowser(Context context, String url) {
        Intent intent = new Intent();
        intent.setAction("android.intent.action.VIEW");
        Uri content_url = Uri.parse(url);
        intent.setData(content_url);
        context.startActivity(intent);
    }

    public static void openUri(Context context, String uri) {
        Intent it = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        it.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(it);
    }

    public static Uri getPathUri(Context context, String path) {
        Uri uri;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            uri = FileProvider.getUriForFile(context, getProviderPackageName(context), new File(path));
        } else {
            uri = Uri.fromFile(new File(path));
        }
        return uri;
    }

    /**
     * 根据路径打开文件
     *
     * @param context 上下文
     * @param path    文件路径
     */
    public static void openFileByPath(Context context, String path) {
        if (context == null || path == null)
            return;
        Intent intent = new Intent();
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.setAction(Intent.ACTION_VIEW);
        String type = "*/*";
        String suffix = FileUtils.getFileExtension(path);
        if (suffix != null && fileTypes.containsKey(suffix)) {
            type = fileTypes.get(suffix);
        }
        try {
            Uri uri;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                uri = FileProvider.getUriForFile(context, getProviderPackageName(context), new File(path));
            } else {
                uri = Uri.fromFile(new File(path));
            }
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.setDataAndType(uri, type);
            context.startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static ShizukuUtils getShizukuUtils(Context context) {
        if (shizukuUtils == null) {
            shizukuUtils = new ShizukuUtils(context);
        }
        return shizukuUtils;
    }

    private static String tmpPath(Context context, Uri uri) {
        File documentsFile = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
        if (!documentsFile.exists()) {
            documentsFile.mkdirs();
        }
        File tmp = new File(documentsFile, ".temp.apk");
        try (InputStream inputStream = context.getContentResolver().openInputStream(uri);
             FileOutputStream outputStream = new FileOutputStream(tmp)) {
            if (inputStream == null) return null;
            StreamUtils.copyStream(inputStream, outputStream);
            return tmp.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    private static String tmpPath(String path) {
        File documentsFile = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
        if (!documentsFile.exists()) {
            documentsFile.mkdirs();
        }
        File tmp = new File(documentsFile, ".temp.apk");
        try (FileInputStream inputStream = new FileInputStream(path);
             FileOutputStream outputStream = new FileOutputStream(tmp)) {
            StreamUtils.copyStream(inputStream, outputStream);
            return tmp.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 判断Shizuku是否可用
     *
     * @return Shizuku可用返回true，否则false
     */
    public static boolean isShizukuEnabled() {
        return Shizuku.pingBinder();
    }

    /**
     * 使用Shizuku安装Apk
     *
     * @param context     当前所处上下文环境
     * @param path        APK路径
     * @param packageName 安装的APK包名
     */
    public static void installApkByShizuku(Context context, String path, String packageName) {
        ShizukuUtils utils = getShizukuUtils(context);
        utils.use(() -> {
            ShizukuUtils.Provider provider = utils.getProvider();
            String tmpPath = tmpPath(path);
            File file = new File(tmpDir, ".temp.apk");
            provider.exec("mkdir -p " + tmpDir.getAbsolutePath());
            provider.exec("cp '" + tmpPath + "' '" + file.getAbsolutePath() + "'");
            provider.exec("pm install " + file.getAbsolutePath());
            provider.exec("monkey -p " + packageName + " -c android.intent.category.LAUNCHER 1");
        });
    }

    /**
     * 使用Shizuku安装Apk
     *
     * @param context     当前所处上下文环境
     * @param uri         APK文件Uri
     * @param packageName 安装的APK包名
     */
    public static void installApkByShizuku(Context context, Uri uri, String packageName) {
        ShizukuUtils utils = getShizukuUtils(context);
        utils.use(() -> {
            ShizukuUtils.Provider provider = utils.getProvider();
            String tmpPath = tmpPath(context, uri);
            File file = new File(tmpDir, ".temp.apk");
            provider.exec("mkdir -p " + tmpDir.getAbsolutePath());
            provider.exec("cp '" + tmpPath + "' '" + file.getAbsolutePath() + "'");
            provider.exec("pm install " + file.getAbsolutePath());
            provider.exec("monkey -p " + packageName + " -c android.intent.category.LAUNCHER 1");
        });
    }

    /**
     * 打开APK进行安装
     *
     * @param context 当前所处上下文环境
     * @param path    APK路径
     */
    public static void installApk(Context context, String path) {
        Uri uri;
        Intent intent = new Intent();
        intent.setAction(Intent.ACTION_VIEW);
        intent.addCategory(Intent.CATEGORY_DEFAULT);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            uri = FileProvider.getUriForFile(context, getProviderPackageName(context), new File(path));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } else {
            uri = Uri.fromFile(new File(path));
        }
        intent.setDataAndType(uri, "application/vnd.android.package-archive");
        if (!context.getPackageManager().queryIntentActivities(intent, 0).isEmpty()) {
            context.startActivity(intent);
        }
    }

    /**
     * 打开APK进行安装
     *
     * @param context 当前所处上下文环境
     * @param uri     APK文件 URi
     */
    public static void installApk(Context context, Uri uri) {
        Intent intent = new Intent();
        intent.setAction(Intent.ACTION_VIEW);
        intent.addCategory(Intent.CATEGORY_DEFAULT);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        intent.setDataAndType(uri, "application/vnd.android.package-archive");
        if (!context.getPackageManager().queryIntentActivities(intent, 0).isEmpty()) {
            context.startActivity(intent);
        }
    }

    public static boolean checkAppInstalled(Context context, String pkgName) {
        if (TextUtils.isEmpty(pkgName)) {
            return false;
        }
        try {
            context.getPackageManager().getPackageInfo(pkgName, 0);
        } catch (Exception x) {
            return false;
        }
        return true;
    }

    /**
     * 启动系统图片选择器
     */
    public static void openSystemImagePicker(Activity activity, int requestCode) {
        Intent intent = new Intent(
                Intent.ACTION_PICK,
                android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        );
        activity.startActivityForResult(intent, requestCode);
    }

    /**
     * 从系统图片选择器返回的结果获取图片路径
     *
     * @param data Intent
     */
    public static String getImagePathFromActivityResult(Context context, Intent data) {
        Uri selectedImage = data.getData();
        String[] filePathColumn = {MediaStore.Images.Media.DATA};
        Cursor cursor = context.getContentResolver().query(selectedImage,
                filePathColumn, null, null, null);
        cursor.moveToFirst();
        int columnIndex = cursor.getColumnIndex(filePathColumn[0]);
        String picturePath = cursor.getString(columnIndex);
        cursor.close();
        return picturePath;
    }

    /**
     * 将文本拷贝到剪切板
     * @param text 剪切板内容
     */
    public static void copyText(Context context, String text) {
        ClipboardManager clipboardManager = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        clipboardManager.setPrimaryClip(ClipData.newPlainText("", text));
    }

    /**
     * 获取剪切板文本
     */
    public static String getClipboardText(Context context) {
        ClipboardManager clipboardManager = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clipData = clipboardManager.getPrimaryClip();
        if (clipData != null && clipData.getItemCount() > 0) {
            return clipData.getItemAt(0).getText().toString();
        }
        return null;
    }
}
