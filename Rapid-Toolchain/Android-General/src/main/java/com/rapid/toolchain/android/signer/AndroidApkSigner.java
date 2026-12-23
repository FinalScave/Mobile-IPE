package com.rapid.toolchain.android.signer;

import android.content.Context;

import com.android.apksigner.ApkSignerTool;
import com.rapid.api.project.toolchain.android.signer.ApkSigner;
import com.rapid.api.project.toolchain.android.signer.KeyGenParams;
import com.rapid.api.project.toolchain.android.signer.KeyStoreParams;
import com.rapid.api.project.toolchain.android.signer.KeyType;
import com.rapid.api.project.toolchain.android.signer.TestKey;
import com.rapid.framework.data.Property;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AndroidApkSigner implements ApkSigner {
    private Property<TestKey> testKey = new Property<>(new AndroidTestKey());

    @Override
    public Property<TestKey> testKey() {
        return testKey;
    }

    @Override
    public void generateKey(KeyGenParams params) throws Exception {
        CertAndKeyGen.generate(params);
    }

    @Override
    public void signApk(KeyStoreParams storeParams, String apkInputPath, String apkOutputPath) throws Throwable {
        List<String> commands = new ArrayList<>();
        commands.add("sign");
        commands.add("--in");
        commands.add(apkInputPath);
        commands.add("--out");
        commands.add(apkOutputPath);
        /*commands.add("--v2-signing-enabled");
        commands.add("true");*/
        if (storeParams.type == KeyType.X509) {
            commands.add("--key");
            commands.add(storeParams.storePath);
            commands.add("--cert");
            commands.add(storeParams.keyAliasOrX509Path);
        } else {
            commands.add("--ks");
            commands.add(storeParams.storePath);
            commands.add("--ks-key-alias");
            commands.add(storeParams.keyAliasOrX509Path);
            commands.add("--ks-pass");
            commands.add("pass:" + storeParams.storePassword);
            commands.add("--key-pass");
            commands.add("pass:" + storeParams.keyPassword);
        }
        ApkSignerTool.main(commands.toArray(new String[0]));
    }

    @Override
    public boolean isInstalled(Context context) {
        return testKey.get().isInstalled(context);
    }

    @Override
    public void install(Context context) throws IOException {
        testKey.get().install(context);
    }
}
