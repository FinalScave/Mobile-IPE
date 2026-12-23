package cn.tiecode.foundation.tool;

import android.content.Context;
import android.net.Uri;
import android.widget.Toast;

import com.qiplat.open.ui.widget.dialog.QiBottomDialog;
import com.qiplat.open.ui.widget.dialog.QiBottomTextInputDialog;
import com.rapid.util.file.FileUtils;
import com.rapid.util.android.SAFUtils;
import com.rapid.util.zip.ZipUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import cn.tiecode.foundation.project.TieLibKeys;
import cn.tiecode.foundation.project.TiecodeProject;

/**
 * 绳包安装器
 *
 * @author Scave
 */
public final class LibInstaller {

    private final Context context;
    private final File libInstallDir;

    public LibInstaller(Context context, TiecodeProject project) {
        this.context = context;
        this.libInstallDir = project.getLibInstallDir();
    }

    public LibInstaller(Context context, File libInstallDir) {
        this.context = context;
        this.libInstallDir = libInstallDir;
    }

    //==================================== 安装绳包功能封装
    public void installLib(String path, OnInstallListener listener) {
        listener.onStart();
        StreamReader reader = new StreamReader() {
            @Override
            public InputStream readEntry() throws IOException {
                return SAFUtils.getInputForPath(context, path);
            }

            @Override
            public InputStream readAll() throws IOException {
                return SAFUtils.getInputForPath(context, path);
            }
        };
        String filename = FileUtils.getFilePrefix(path);
        File newLibDir = new File(libInstallDir, filename);
        if (newLibDir.exists()) {
            listener.onDuplicate();
            QiBottomDialog dialog = QiBottomDialog.make(context);
            dialog.setCancelable(false);
            dialog.setTitle("选择解决方案");
            dialog.setContent("1. 覆盖安装\n2. 更名绳包");
            dialog.setPositiveButton("覆盖安装", v -> {
                FileUtils.deleteChildren(newLibDir);
                installAndReport(reader, newLibDir, listener);
                dialog.dismiss();
            });
            dialog.setExtraButton("更名绳包", v -> {
                renameLib(reader, listener);
                dialog.dismiss();
            });
            dialog.setNegativeButton("取消", v -> {
                listener.onCancel();
                dialog.dismiss();
            });
        } else {
            newLibDir.mkdirs();
            installAndReport(reader, newLibDir, listener);
        }
    }

    public void installLib(Uri uri, OnInstallListener listener) {
        listener.onStart();
        StreamReader reader = new StreamReader() {
            @Override
            public InputStream readEntry() throws IOException {
                return context.getContentResolver().openInputStream(uri);
            }

            @Override
            public InputStream readAll() throws IOException {
                return context.getContentResolver().openInputStream(uri);
            }
        };
        String filename = FileUtils.getFilePrefix(uri.getPath());
        File newLibDir = new File(libInstallDir, filename);
        if (newLibDir.exists()) {
            listener.onDuplicate();
            QiBottomDialog dialog = QiBottomDialog.make(context);
            dialog.setCancelable(false);
            dialog.setTitle("选择解决方案");
            dialog.setContent("1. 覆盖安装\n2. 更名绳包");
            dialog.setPositiveButton("覆盖安装", v -> {
                FileUtils.deleteChildren(newLibDir);
                installAndReport(reader, newLibDir, listener);
                dialog.dismiss();
            });
            dialog.setExtraButton("更名绳包", v -> {
                renameLib(reader, listener);
                dialog.dismiss();
            });
            dialog.setNegativeButton("取消", v -> {
                listener.onCancel();
                dialog.dismiss();
            });
        } else {
            newLibDir.mkdirs();
            installAndReport(reader, newLibDir, listener);
        }
    }

    private void renameLib(StreamReader reader, OnInstallListener listener) {
        QiBottomTextInputDialog dialog = QiBottomTextInputDialog.make(context);
        dialog.setCancelable(false);
        dialog.setTitle("输入安装名称");
        dialog.setInputHint("名称");
        dialog.setPositiveButton("确定", v -> {
            String name = dialog.getText();
            if (name.isEmpty()) {
                Toast.makeText(context, "请输入名称", Toast.LENGTH_SHORT).show();
                return;
            }
            File newLibDir = new File(libInstallDir, name);
            newLibDir.mkdirs();
            installAndReport(reader, newLibDir, listener);
            dialog.dismiss();
        });
        dialog.setNegativeButton("取消", v -> {
            listener.onCancel();
            dialog.dismiss();
        });
    }

    private void installAndReport(StreamReader reader, File outputDir, OnInstallListener listener) {
        if (unzipLib(reader, outputDir)) {
            listener.onSuccess();
        } else {
            FileUtils.delete(outputDir);
            listener.onFailure();
        }
    }

    private boolean unzipLib(StreamReader reader, File outputDir) {
        try {
            InputStream entryStream = reader.readEntry();
            if (!ZipUtils.hasEntry(entryStream, TieLibKeys.LIB_PROPERTY_FILE)) {
                throw new IOException("非法绳包!");
            }
            InputStream zipIn = reader.readAll();
            ZipUtils.unzipSteam(zipIn, outputDir.getPath());
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public interface OnInstallListener {
        void onStart();

        void onDuplicate();

        void onCancel();

        void onSuccess();

        void onFailure();
    }

    private interface StreamReader {
        InputStream readEntry() throws IOException;

        InputStream readAll() throws IOException;
    }
}
