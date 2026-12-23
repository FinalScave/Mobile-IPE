package com.rapid.api.ext.file;

import com.rapid.framework.BackgroundTask;
import com.rapid.framework.vfs.AsyncVirtualFile;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.util.file.StreamUtils;
import com.rapid.util.function.Consumer;

import java.io.IOException;

public final class VirtualFileReader {
    public static void readString(VirtualFile virtualFile, Consumer<String> consumer) {
        if (virtualFile instanceof AsyncVirtualFile) {
            BackgroundTask.getInstance().execute(() -> {
                consumer.accept(readString(virtualFile));
            });
        } else {
            consumer.accept(readString(virtualFile));
        }
    }

    public static void readBytes(VirtualFile virtualFile, Consumer<byte[]> consumer) {
        if (virtualFile instanceof AsyncVirtualFile) {
            BackgroundTask.getInstance().execute(() -> {
                consumer.accept(readBytes(virtualFile));
            });
        } else {
            consumer.accept(readBytes(virtualFile));
        }
    }

    public static String readString(VirtualFile virtualFile) {
        try {
            String text = StreamUtils.readStream(virtualFile.openInputStream());
            return text;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static byte[] readBytes(VirtualFile virtualFile) {
        try {
            byte[] bytes = StreamUtils.readStreamBytes(virtualFile.openInputStream());
            return bytes;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
