package com.rapid.util.android;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.UriPermission;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import androidx.documentfile.provider.DocumentFile;
import com.rapid.util.text.StringUtils;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class SAFUtils {
    public static String ROOT = Environment.getExternalStorageDirectory().getPath() + "/";

    /**
     * 将文件路径转换为Uri路径
     *
     * @param path 文件路径
     */
    public static String transPath(String path) {
        if (path.startsWith("/storage/emulated/0/")) {
            path = path.replace("/storage/emulated/0/", "");
        }
        try {
            return "content://com.android.externalstorage.documents/tree/primary%3A"
                    + URLEncoder.encode(path, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            path = path.replace("/", "%2F");
            path = path.replace("#", "%23");
            return "content://com.android.externalstorage.documents/tree/primary%3A" + path;
        }
    }

    /**
     * 将文件路径转换为Uri路径
     *
     * @param path 文件路径
     */
    public static Uri transPath2(String path) {
        String[] paths = path.replaceAll("/storage/emulated/0/Android/data", "").split("/");
        StringBuilder stringBuilder = new StringBuilder("content://com.android.externalstorage.documents/tree/primary%3AAndroid%2Fdata/document/primary%3AAndroid%2Fdata");
        for (String p : paths) {
            if (p.length() == 0) continue;
            stringBuilder.append("%2F").append(p.replace("#", "%23"));
        }
        return Uri.parse(stringBuilder.toString());
    }

    /**
     * 将Uri路径转为普通路径
     * @param path Uri路径
     */
    public static String treeToPath(String path) {
        String path2;
        if (path.contains("content://com.android.externalstorage.documents/tree/primary%3AAndroid%2Fdata/document/primary")) {
            path2 = path.replace("content://com.android.externalstorage.documents/tree/primary%3AAndroid%2Fdata/document/primary%3A",
                    ROOT);
            path2 = path2.replace("%2F", "/");
        } else {
            path2 = ROOT + StringUtils.subString(path + "$$", "document/primary%3A", "$$").replace("%2F", "/");
        }
        try {
            return URLDecoder.decode(path2, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return path2;
    }

    /**
     * 将Uri路径转为普通路径
     * @param path Uri路径
     */
    public static String treeToPathNonEncoded(String path) {
        String path2;
        if (path.contains("content://com.android.externalstorage.documents/tree/primary:Android/data/document/primary")) {
            path2 = path.replace("content://com.android.externalstorage.documents/tree/primary:Android/data/document/primary:",
                    ROOT);
            path2 = path2.replace("%2F", "/");
        } else {
            path2 = ROOT + StringUtils.subString(path + "$$", "document/primary:", "$$").replace("%2F", "/");
        }
        try {
            return URLDecoder.decode(path2, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return path2;
    }

    /**
     * 获取外部根路径的Uri
     */
    public static String getExternalUriPath() {
        return "content://com.android.externalstorage.documents/tree/primary%3A";
    }

    /**
     * 判断是否获得了某个目录的访问权限
     *
     * @param context 当前上下文环境
     */
    public static boolean isGrant(Context context, String uriPath) {
        for (UriPermission persistedUriPermission : context.getContentResolver().getPersistedUriPermissions()) {
            if (persistedUriPermission.isReadPermission()
                    && persistedUriPermission.getUri().toString().equals(uriPath)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否获得了某个目录的访问权限
     *
     * @param context 当前上下文环境
     */
    public static boolean isGrant(Context context, Uri uri) {
        for (UriPermission persistedUriPermission : context.getContentResolver().getPersistedUriPermissions()) {
            if (persistedUriPermission.isReadPermission()
                    && persistedUriPermission.getUri().equals(uri)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 直接获取Android/data下的Uri
     */
    public static DocumentFile getDocumentFile(Context context, String path) {
        String uriPath = transPath(path);
        return DocumentFile.fromSingleUri(context, Uri.parse(uriPath));
    }


    /**
     * 根据SD Uri路径和子路径得到SAF DocumentFile
     *
     * @param context 当前上下文
     * @param path    路径
     */
    public static DocumentFile getDocumentFile(Context context, String sdcardUri, String path) {
        DocumentFile document = DocumentFile.fromTreeUri(context, Uri.parse(sdcardUri));
        String[] parts = path.split("/");
        for (int i = 3; i < parts.length; i++) {
            document = document.findFile(parts[i]);
        }
        return document;
    }

    /**
     * 请求访问指定目录权限
     *
     * @param uri        路径Uri
     * @param context     当前Activity
     * @param requestCode 请求码
     */
    public static void startFor(Uri uri, Activity context, int requestCode) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
                        | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                        | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, uri);
        }
        context.startActivityForResult(intent, requestCode);
    }

    /**
     * 请求访问指定目录权限
     *
     * @param pathUri        路径Uri
     * @param context     当前Activity
     * @param requestCode 请求码
     */
    public static void startFor(String pathUri, Activity context, int requestCode) {
        Uri uri = Uri.parse(pathUri);
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
                        | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                        | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, uri);
        }
        context.startActivityForResult(intent, requestCode);
    }

    /**
     * 请求Android/data的访问权限
     *
     * @param context     当前Activity
     * @param requestCode 请求码
     */
    public static void startForRoot(Activity context, int requestCode) {
        Uri uri1 = Uri.parse("content://com.android.externalstorage.documents/tree/primary%3AAndroid%2Fdata");
        DocumentFile documentFile = DocumentFile.fromTreeUri(context, uri1);
        Intent intent1 = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent1.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            intent1.putExtra(DocumentsContract.EXTRA_INITIAL_URI, documentFile.getUri());
        }
        context.startActivityForResult(intent1, requestCode);
    }

    public static InputStream getInputForPath(Context context, String path) throws FileNotFoundException {
        InputStream stream;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && path.startsWith(ROOT + "Android/data")) {
            Uri uri = SAFUtils.transPath2(path);
            stream = context.getContentResolver().openInputStream(uri);
        } else {
            stream = new FileInputStream(path);
        }
        return stream;
    }
}
