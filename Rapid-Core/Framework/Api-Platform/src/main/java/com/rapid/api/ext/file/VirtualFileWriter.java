package com.rapid.api.ext.file;

import android.util.Log;

import com.rapid.framework.BackgroundTask;
import com.rapid.framework.data.variant.BooleanVariant;
import com.rapid.framework.vfs.AsyncVirtualFile;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.local.LocalVirtualFile;
import com.rapid.util.file.FileUtils;
import com.rapid.util.file.StreamUtils;
import com.rapid.util.function.Consumer;

import java.io.File;
import java.io.IOException;

public final class VirtualFileWriter {
    private static final String TAG = "VirtualFileWriter";

    public static void writeString(VirtualFile virtualFile, String text, Consumer<BooleanVariant> result) {
        if (virtualFile instanceof AsyncVirtualFile) {
            BackgroundTask.getInstance().execute(() -> {
                boolean b = writeFileString(virtualFile, text);
                result.accept(BooleanVariant.of(b));
            });
        } else {
            boolean b = writeFileString(virtualFile, text);
            result.accept(BooleanVariant.of(b));
        }
    }

    public static void writeBytes(VirtualFile virtualFile, byte[] bytes, Consumer<BooleanVariant> result) {
        if (virtualFile instanceof AsyncVirtualFile) {
            BackgroundTask.getInstance().execute(() -> {
                boolean b = writeFileBytes(virtualFile, bytes);
                result.accept(BooleanVariant.of(b));
            });
        } else {
            boolean b = writeFileBytes(virtualFile, bytes);
            result.accept(BooleanVariant.of(b));
        }
    }

    public static boolean writeFileString(VirtualFile virtualFile, String text) {
        try {
            if (virtualFile instanceof LocalVirtualFile) {
                // 先保存到临时文件，再重命名为真实的文件名
                File tmpFile = new File(virtualFile.getPath() + ".tmp");
                FileUtils.writeFile(text, tmpFile);
                File physicalFile = ((LocalVirtualFile) virtualFile).getPhysicalFile();
                virtualFile.delete();
                if (!tmpFile.renameTo(physicalFile)) {
                    Log.w(TAG, "writeFileString failed: " + physicalFile);
                    // 重命名失败（应该极其罕见），走默认写逻辑
                    FileUtils.writeFile(text, physicalFile);
                    tmpFile.delete();
                }
            } else {
                StreamUtils.writeStreamString(virtualFile.openOutputStream(), text);
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean writeFileBytes(VirtualFile virtualFile, byte[] bytes) {
        try {
            StreamUtils.writeStreamBytes(virtualFile.openOutputStream(), bytes);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }
}
