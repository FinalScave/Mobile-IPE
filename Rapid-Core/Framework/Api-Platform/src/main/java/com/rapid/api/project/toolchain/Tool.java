package com.rapid.api.project.toolchain;

import com.rapid.api.project.toolchain.android.aapt.Aapt;
import com.rapid.api.project.toolchain.android.aapt.Aapt2;
import com.rapid.api.project.toolchain.android.aidl.Aidl;
import com.rapid.api.project.toolchain.android.apk.ApkGenerator;
import com.rapid.api.project.toolchain.android.d8.D8Compiler;
import com.rapid.api.project.toolchain.android.dx.DXCompiler;
import com.rapid.api.project.toolchain.android.manifest.ManifestMerger;
import com.rapid.api.project.toolchain.android.proguard.Proguard;
import com.rapid.api.project.toolchain.android.r8.R8Compiler;
import com.rapid.api.project.toolchain.android.sdk.AndroidSdk;
import com.rapid.api.project.toolchain.android.signer.ApkSigner;
import com.rapid.api.project.toolchain.android.zipalign.Zipalign;
import com.rapid.api.project.toolchain.java.JavaCompiler;
import com.rapid.api.project.toolchain.java.JavaSdk;
import com.rapid.framework.data.Key;

/**
 * 可直接调用的工具链组件
 */
public interface Tool {
    Key<AndroidSdk> ANDROID_SDK = new Key<>(AndroidSdk.class, "androidSdk");
    Key<Aapt> AAPT = new Key<>(Aapt.class, "aapt");
    Key<Aapt2> AAPT2 = new Key<>(Aapt2.class, "aapt2");
    Key<Aidl> AIDL = new Key<>(Aidl.class, "aidl");
    Key<Zipalign> ZIPALIGN = new Key<>(Zipalign.class, "zipalign");
    Key<D8Compiler> D8 = new Key<>(D8Compiler.class, "d8");
    Key<R8Compiler> R8 = new Key<>(R8Compiler.class, "r8");
    Key<DXCompiler> DX = new Key<>(DXCompiler.class, "dx");
    Key<Proguard> PROGUARD = new Key<>(Proguard.class, "proguard");
    Key<ManifestMerger> MANIFEST_MERGER = new Key<>(ManifestMerger.class, "manifestMerger");
    Key<ApkSigner> APK_SIGNER = new Key<>(ApkSigner.class, "apkSigner");
    Key<ApkGenerator> APK_GENERATOR = new Key<>(ApkGenerator.class, "apkGenerator");
    Key<JavaSdk> JAVA_SDK = new Key<>(JavaSdk.class, "javaSdk");
    Key<JavaCompiler> JAVA_COMPILER = new Key<>(JavaCompiler.class, "javac");

    interface OnExecutionCallback {
        /**
         * 输出一行
         * @param line 输出行文本内容
         */
        void onPrintLine(LogLevel logLevel, String line);
    }

    enum LogLevel {
        INFO,
        WARNING,
        ERROR
    }
}
