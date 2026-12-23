package com.rapid.fcp;

import android.annotation.SuppressLint;
import android.content.ContentProvider;
import android.content.Context;
import android.content.pm.ProviderInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;

import com.rapid.fcp.key.MethodKeys;

import java.io.File;
import java.io.FileNotFoundException;
import java.lang.reflect.Field;

public class FileCopyContentProvider extends FileProvider {
    @SuppressLint("PrivateApi")
    @Override
    public void attachInfo(@NonNull Context context, @NonNull ProviderInfo info) {
        info.exported = false;
        super.attachInfo(context, info);
        info.exported = true;
        try {
            Field field = ContentProvider.class.getDeclaredField("mExported");
            field.set(this, true);
        } catch (Exception ignore) {
        }
    }

    @Nullable
    @Override
    public Bundle call(@NonNull String method, @Nullable String arg, @Nullable Bundle extras) {
        switch (method) {
            case MethodKeys.GET_FILES:
                return TransferContext.getInstance().getFiles();
        }
        return super.call(method, arg, extras);
    }

    @Override
    public ParcelFileDescriptor openFile(@NonNull Uri uri, @NonNull String mode) throws FileNotFoundException {
        int modeInt = modeToMode(mode);
        System.out.println("====uri: " + uri);
        File file = new File(uri.getEncodedPath());
        return ParcelFileDescriptor.open(file, modeInt);
    }

    private static int modeToMode(String mode) {
        int modeBits;
        if ("r".equals(mode)) {
            modeBits = ParcelFileDescriptor.MODE_READ_ONLY;
        } else if ("w".equals(mode) || "wt".equals(mode)) {
            modeBits = ParcelFileDescriptor.MODE_WRITE_ONLY
                    | ParcelFileDescriptor.MODE_CREATE
                    | ParcelFileDescriptor.MODE_TRUNCATE;
        } else if ("wa".equals(mode)) {
            modeBits = ParcelFileDescriptor.MODE_WRITE_ONLY
                    | ParcelFileDescriptor.MODE_CREATE
                    | ParcelFileDescriptor.MODE_APPEND;
        } else if ("rw".equals(mode)) {
            modeBits = ParcelFileDescriptor.MODE_READ_WRITE
                    | ParcelFileDescriptor.MODE_CREATE;
        } else if ("rwt".equals(mode)) {
            modeBits = ParcelFileDescriptor.MODE_READ_WRITE
                    | ParcelFileDescriptor.MODE_CREATE
                    | ParcelFileDescriptor.MODE_TRUNCATE;
        } else {
            throw new IllegalArgumentException("Invalid mode: " + mode);
        }
        return modeBits;
    }
}
