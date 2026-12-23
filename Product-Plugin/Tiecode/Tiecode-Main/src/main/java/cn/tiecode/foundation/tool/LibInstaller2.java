package cn.tiecode.foundation.tool;

import android.content.Context;
import android.net.Uri;
import android.widget.Toast;

import com.qiplat.open.ui.widget.dialog.QiBottomDialog;
import com.qiplat.open.ui.widget.dialog.QiBottomTextInputDialog;
import com.rapid.api.Platform;
import com.rapid.util.file.FileUtils;
import com.rapid.util.android.SAFUtils;
import com.rapid.util.zip.ZipUtils;

import org.json.JSONException;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.api.PublicPathExt;
import cn.tiecode.foundation.project.TieLibKeys;
import cn.tiecode.foundation.project.TieLibrary;
import cn.tiecode.html.project.TiecodeHtmlProject;

/**
 * 绳包安装器2，用于打开结绳导入绳包自动识别绳包类型
 *
 * @author Scave
 */
public final class LibInstaller2 {

    private final Context context;

    public LibInstaller2(Context context) {
        this.context = context;
    }

    //==================================== 安装绳包功能封装
    public void installLib(String path, OnInstallListener listener) {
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
        File libInstallDir = getLibInstallDir(reader);
        if (libInstallDir == null) {
            listener.onFailure();
            return;
        }
        String filename = FileUtils.getFilePrefix(path);
        File newLibDir = new File(libInstallDir, filename);
        if (newLibDir.exists()) {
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
                renameLib(reader, libInstallDir, listener);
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
        File libInstallDir = getLibInstallDir(reader);
        if (libInstallDir == null) {
            listener.onFailure();
            return;
        }
        String filename = FileUtils.getFilePrefix(uri.getPath());
        File newLibDir = new File(libInstallDir, filename);
        if (newLibDir.exists()) {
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
                renameLib(reader, libInstallDir, listener);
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

    private void renameLib(StreamReader reader, File libInstallDir, OnInstallListener listener) {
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

    private File getLibInstallDir(StreamReader reader) {
        try {
            String text = null;
            InputStream entryStream = reader.readEntry();
            ZipInputStream inZip = new ZipInputStream(entryStream);
            ZipEntry zipEntry;
            while ((zipEntry = inZip.getNextEntry()) != null) {
                String name = zipEntry.getName();
                if (!zipEntry.isDirectory() && TieLibKeys.LIB_PROPERTY_FILE.equals(name)) {
                    int len;
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buffer = new byte[1024];
                    while ((len = inZip.read(buffer)) != -1) {
                        out.write(buffer, 0, len);
                        out.flush();
                    }
                    text = out.toString();
                    out.close();
                    break;
                }
            }
            entryStream.close();
            inZip.close();
            if (text != null) {
                String libsDir = Platform.getSystemPath().getPublicPath(PublicPathExt.LIBS);
                TieLibrary library = TieLibrary.readFromJSON(text);
                if (library.project.contains("android")) {
                    return new File(libsDir, TiecodeAppProject.LIB_INSTALL_DIR);
                } else if (library.project.contains("webpage")) {
                    return new File(libsDir, TiecodeHtmlProject.LIB_INSTALL_DIR);
                }
            }
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
        return null;
    }

    private boolean unzipLib(StreamReader reader, File outputDir) {
        try {
            InputStream zipIn = reader.readAll();
            ZipUtils.unzipSteam(zipIn, outputDir.getPath());
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public interface OnInstallListener {
        void onCancel();

        void onSuccess();
        void onFailure();
    }

    private interface StreamReader {
        InputStream readEntry() throws IOException;

        InputStream readAll() throws IOException;
    }
}
