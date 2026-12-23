package com.rapid.fcp;

import android.content.Context;
import android.content.Intent;

import androidx.core.util.Consumer;

import com.rapid.fcp.key.Constants;
import com.rapid.fcp.model.FileItem;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件复制操作工具类
 */
public final class FileCopyServer {
    /**
     * 通知本协议下所有已启动的联盟成员App，文件进行拷贝
     */
    public void notifyUnion(Context context) {
        FcpUnion.forEachApp(appId -> {
            Intent intent = new Intent(Constants.ACTION_FILE_WILL_COPY);
            intent.putExtra(Constants.KEY_SENDER_PKG, context.getPackageName());
            intent.setPackage(appId);
            context.sendBroadcast(intent);
        });
    }

    /**
     * 置入要准备开放复制的文件，等待联盟成员App查询
     */
    public void putWillCopyFiles(List<File> files) {
        List<FileItem> toBeTransferred = new ArrayList<>();
        for (File file : files) {
            if (file.isDirectory()) {
                scan(file, file, toBeTransferred);
            } else {
                FileItem fileItem = new FileItem(file.getPath(), file.getName());
                toBeTransferred.add(fileItem);
            }
        }
        TransferContext.getInstance().setFiles(toBeTransferred);
    }

    private static void scan(File root, File file, List<FileItem> result) {
        if (file.isFile()) {
            String relativePath = relativePath(root.getPath(), file.getPath());
            relativePath = root.getName() + File.separator + relativePath;
            FileItem fileItem = new FileItem(file.getPath(), relativePath);
            result.add(fileItem);
        } else if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File subFile : files) {
                    scan(root, subFile, result);
                }
            }
        }
    }

    private static String relativePath(String rootPath, String filePath) {
        if (rootPath.endsWith(File.separator)) {
            rootPath = rootPath.substring(0, rootPath.length() - 1);
        }
        if (filePath.endsWith(File.separator)) {
            filePath = filePath.substring(0, filePath.length() - 1);
        }
        if (filePath.startsWith(rootPath)) {
            String string = filePath.substring(rootPath.length());
            if (string.startsWith(File.separator)) {
                string = string.substring(1);
            }
            return string;
        }
        return filePath;
    }
}
