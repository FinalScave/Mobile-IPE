package com.rapid.toolchain.android.binary;

import android.content.Context;

import com.rapid.api.project.toolchain.LocalBinary;
import com.rapid.api.project.toolchain.android.aapt.Aapt;

public class LocalPrivateAapt extends LocalBinary implements Aapt {
    public LocalPrivateAapt(Context context) {
        super(context.getApplicationInfo().nativeLibraryDir + "/libaapt.so");
    }
}
