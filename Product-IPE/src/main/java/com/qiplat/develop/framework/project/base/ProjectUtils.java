package com.qiplat.develop.framework.project.base;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;

import com.qiplat.open.ui.widget.dialog.QiBottomDialog;
import com.rapid.api.Platform;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.framework.project.primary.ProjectImportingCallback;
import com.rapid.api.project.Project;
import com.rapid.api.project.preview.DefaultProjectPreview;
import com.rapid.util.file.FileUtils;
import com.rapid.util.android.SAFUtils;
import com.rapid.util.zip.ZipUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * 导入工程操作工具类
 *
 * @author Scave
 */
public final class ProjectUtils {

    /**
     * 加载备份
     *
     * @param uri 欲加载的备份文件Uri
     */
    public static void loadBackup(Context context, Uri uri, ProjectImportingCallback callback) {
        try {
            ContentResolver contentResolver = context.getContentResolver();
            InputStream jsonIn = contentResolver.openInputStream(uri);
            InputStream zipIn = contentResolver.openInputStream(uri);
            loadBackup(context, jsonIn, zipIn, callback);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * 加载备份
     *
     * @param qszPath 欲加载的备份文件路径
     */
    public static void loadBackup(Context context, String qszPath, ProjectImportingCallback callback) {
        try {
            InputStream jsonIn = SAFUtils.getInputForPath(context, qszPath);
            InputStream zipIn = SAFUtils.getInputForPath(context, qszPath);
            loadBackup(context, jsonIn, zipIn, callback);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * 加载备份
     *
     * @param jsonIn 欲加载的备份文件输入流
     */
    public static void loadBackup(Context context, InputStream jsonIn, InputStream zipIn, ProjectImportingCallback callback) {
        try {
            JSONObject object = getProjectJson(jsonIn);
            if (object == null) {
                callback.onFailure();
                jsonIn.close();
            } else {
                ExecutorService service = Executors.newFixedThreadPool(1);
                String name;
                if (object.has("project_name")) {
                    name = object.getString("project_name");
                } else {
                    name = object.getString(Project.NAME);
                }
                String projectDir = Platform.getSystemPath().getPublicPath(PublicPath.PROJECTS);
                File dir = new File(projectDir + File.separator + name);
                if (dir.exists()) {
                    QiBottomDialog dialog =  QiBottomDialog.make(context);
                    dialog.setTitle("提示");
                    dialog.setContent("工程: " + name + "已存在，是否覆盖？");
                    dialog.setCancelable(false);
                    dialog.setPositiveButton("确定", v -> {
                        service.execute(() -> {
                            try {
                                FileUtils.delete(dir);
                                DefaultProjectPreview project = loadQSZ(zipIn, dir);
                                callback.onSuccess(project);
                            } catch (Exception e) {
                                e.printStackTrace();
                                callback.onFailure();
                            }
                            service.shutdown();
                        });
                        dialog.dismiss();
                    });
                    dialog.show();
                } else {
                    service.execute(() -> {
                        try {
                            DefaultProjectPreview project = loadQSZ(zipIn, dir);
                            callback.onSuccess(project);
                        } catch (Exception e) {
                            e.printStackTrace();
                            callback.onFailure();
                        }
                        service.shutdown();
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            callback.onFailure();
        }
    }

    private static JSONObject getProjectJson(Context context, String path) throws IOException, JSONException {
        InputStream zipIn = SAFUtils.getInputForPath(context, path);
        return getProjectJson(zipIn);
    }

    private static JSONObject getProjectJson(InputStream jsonIn) throws IOException, JSONException {
        ZipInputStream inZip = new ZipInputStream(jsonIn);
        ZipEntry zipEntry;
        while ((zipEntry = inZip.getNextEntry()) != null) {
            String name = zipEntry.getName();
            if (!zipEntry.isDirectory() && Project.FILE_PROPERTY.equals(name)) {
                int len;
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[1024];
                while ((len = inZip.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                    out.flush();
                }
                String text = out.toString();
                out.close();
                return new JSONObject(text);
            }
        }
        inZip.close();
        return null;
    }

    private static DefaultProjectPreview loadQSZ(InputStream zipIn, File projectDir)
            throws IOException, JSONException {
        ZipUtils.unzipSteam(zipIn, projectDir.getAbsolutePath());
        return new DefaultProjectPreview(projectDir);
    }

}