package com.rapid.fcp;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.os.Parcelable;
import android.text.TextUtils;

import com.rapid.fcp.key.Constants;
import com.rapid.fcp.key.MethodKeys;
import com.rapid.fcp.model.FileItem;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public final class FileCopyClient {

    public boolean hasWillCopyFiles() {
        return TransferContext.getInstance().hasWillCopyFiles();
    }

    public List<FileItem> getWillCopyFiles(Context context) {
        String senderPkg = TransferContext.getInstance().getSenderPkg();
        if (senderPkg == null) {
            return null;
        }
        Uri uri = Uri.parse("content://" + senderPkg + "."
                + FileCopyContentProvider.class.getSimpleName());
        Bundle bundle = context.getContentResolver().call(
                uri,
                MethodKeys.GET_FILES,
                null,
                null
        );
        if (bundle == null) {
            return null;
        }
        bundle.setClassLoader(FileCopyClient.class.getClassLoader());
        Parcelable[] parcelables = bundle.getParcelableArray(Constants.KEY_FILES);
        if (parcelables == null) {
            return null;
        }
        List<FileItem> result = new ArrayList<>();
        for (Parcelable parcelable : parcelables) {
            result.add((FileItem) parcelable);
        }
        return result;
    }

    /**
     * 将文件拷贝到指定目录下
     *
     * @param fileItems 取到的欲复制的文件集
     * @param dir       欲复制到的目录
     * @return 返回成功复制的文件
     */
    public List<FileItem> copyFilesDirect(Context context, List<FileItem> fileItems, File dir) {
        List<FileItem> result = new ArrayList<>();
        loop:
        for (FileItem fileItem : fileItems) {
            try {
                FileInputStream in = new FileInputStream(fileItem.absolutePath);
                File outputFile = new File(dir, fileItem.relativePath);
                File parentFile = outputFile.getParentFile();
                if (!parentFile.exists()) {
                    parentFile.mkdirs();
                }
                FileOutputStream out = new FileOutputStream(outputFile);
                byte[] bytes = new byte[1024];
                while (true) {
                    int read = in.read(bytes);
                    if (read == -1) {
                        in.close();
                        out.close();
                        result.add(fileItem);
                        continue loop;
                    }
                    out.write(bytes, 0, read);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        notifyServerFileCopied(context);
        return result;
    }

    public List<FileItem> copyFilesByContentProvider(Context context, List<FileItem> fileItems, File dir) {
        List<FileItem> result = new ArrayList<>();
        ContentResolver contentResolver = context.getContentResolver();
        loop:
        for (FileItem fileItem : fileItems) {
            Uri uri = Uri.parse("content://"
                    + TransferContext.getInstance().getSenderPkg()
                    +"."
                    + FileCopyContentProvider.class.getSimpleName()
                    + "#" + fileItem.absolutePath);
            try {
                InputStream inputStream = contentResolver.openInputStream(uri);
                System.out.println("====input: " + inputStream);
                ParcelFileDescriptor fileDescriptor = contentResolver.openFileDescriptor(uri, "r");
                if (fileDescriptor == null) {
                    continue;
                }
                FileInputStream in = new FileInputStream(fileDescriptor.getFileDescriptor());
                FileOutputStream out = new FileOutputStream(new File(dir, fileItem.relativePath));
                byte[] bytes = new byte[1024];
                while (true) {
                    int read = in.read(bytes);
                    if (read == -1) {
                        in.close();
                        out.close();
                        result.add(fileItem);
                        continue loop;
                    }
                    out.write(bytes, 0, read);
                }
            } catch (IOException e) {
                // ignore
            }
        }
        notifyServerFileCopied(context);
        return result;
    }

    private void notifyServerFileCopied(Context context) {
        Intent intent = new Intent(Constants.ACTION_FILE_ALREADY_COPIED);
        intent.putExtra(Constants.KEY_SENDER_PKG, context.getPackageName());
        intent.setPackage(TransferContext.getInstance().getSenderPkg());
        context.sendBroadcast(intent);
    }

    private static String getFileName(String path) {
        int i = path.lastIndexOf(File.separator);
        if (i == -1) {
            return path;
        }
        return path.substring(i + File.separator.length());
    }
}
