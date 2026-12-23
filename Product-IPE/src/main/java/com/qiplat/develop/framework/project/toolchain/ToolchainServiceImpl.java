package com.qiplat.develop.framework.project.toolchain;

import android.content.Context;

import androidx.collection.ArrayMap;

import com.rapid.api.Platform;
import com.rapid.api.ext.framework.BaseService;
import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.project.toolchain.Installable;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.framework.data.Key;
import com.rapid.toolchain.android.binary.LocalPrivateAapt;
import com.rapid.toolchain.android.binary.LocalPrivateAapt2;
import com.rapid.toolchain.android.binary.LocalPrivateAidl;
import com.rapid.toolchain.android.binary.LocalPrivateZipalign;
import com.rapid.toolchain.android.d8.EmbedD8Compiler;
import com.rapid.toolchain.android.dx.RapidDXCompiler;
import com.rapid.toolchain.android.manifest.AAManifestMerger;
import com.rapid.toolchain.android.proguard.Proguard531;
import com.rapid.toolchain.android.r8.EmbedR8Compiler;
import com.rapid.toolchain.android.sdk.Android35Sdk;
import com.rapid.toolchain.android.signer.AndroidApkSigner;
import com.rapid.toolchain.java.DefaultJavaSdk;
import com.rapid.toolchain.java.ECJ8Compiler;

import java.io.IOException;
import java.util.Map;

public class ToolchainServiceImpl extends BaseService implements ToolchainService {
    private final Map<Key<? extends Tool>, Tool> toolsMap = new ArrayMap<>();

    public ToolchainServiceImpl(Context context) {
        setTool(Tool.ANDROID_SDK, new Android35Sdk());
        setTool(Tool.AAPT, new LocalPrivateAapt(context));
        setTool(Tool.AAPT2, new LocalPrivateAapt2(context));
        setTool(Tool.AIDL, new LocalPrivateAidl(context));
        setTool(Tool.ZIPALIGN, new LocalPrivateZipalign(context));
        setTool(Tool.D8, new EmbedD8Compiler());
        setTool(Tool.R8, new EmbedR8Compiler());
        setTool(Tool.DX, new RapidDXCompiler());
        setTool(Tool.PROGUARD, new Proguard531());
        setTool(Tool.APK_SIGNER, new AndroidApkSigner());
        setTool(Tool.JAVA_SDK, new DefaultJavaSdk());
        setTool(Tool.JAVA_COMPILER, new ECJ8Compiler());
        setTool(Tool.MANIFEST_MERGER, new AAManifestMerger());
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T extends Tool> T getTool(Key<T> key) {
        return (T) toolsMap.get(key);
    }

    @Override
    public <T extends Tool> void setTool(Key<T> key, T tool) {
        toolsMap.put(key, tool);
    }

    @Override
    public void replaceTool(String identifier, Tool tool) {
        if (identifier == null) {
            return;
        }
        Key<? extends Tool> targetKey = null;
        for (Key<? extends Tool> key : toolsMap.keySet()) {
            if (key.identifier == null) {
                continue;
            }
            if (identifier.equalsIgnoreCase(key.identifier)) {
                targetKey = key;
                break;
            }
        }
        if (targetKey == null || !targetKey.interfaceClass.isAssignableFrom(tool.getClass())) {
            return;
        }
        toolsMap.put(targetKey, tool);
    }

    @Override
    public <T extends Tool> boolean checkToolAndInstall(T tool, Runnable willInstallAction) {
        if (tool == null) {
            return false;
        }
        if (tool instanceof Installable && !((Installable) tool).isInstalled(Platform.getApplicationContext())) {
            try {
                if (willInstallAction != null) {
                    willInstallAction.run();
                }
                ((Installable) tool).install(Platform.getApplicationContext());
            } catch (IOException e) {
                return false;
            }
        }
        return true;
    }
}
