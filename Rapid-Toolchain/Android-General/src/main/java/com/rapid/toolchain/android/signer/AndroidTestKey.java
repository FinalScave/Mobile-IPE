package com.rapid.toolchain.android.signer;

import android.content.Context;

import com.rapid.api.Platform;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.project.toolchain.android.signer.KeyStoreParams;
import com.rapid.api.project.toolchain.android.signer.KeyType;
import com.rapid.api.project.toolchain.android.signer.TestKey;
import com.rapid.util.android.AssetUtils;

import java.io.File;
import java.io.IOException;

public class AndroidTestKey extends TestKey {
    @Override
    public boolean isInstalled(Context context) {
        File pk8File = new File(getTestKeyInstallDir(), "testkey.pk8");
        return pk8File.exists();
    }

    @Override
    public void install(Context context) throws IOException {
        File testKeyInstallDir = getTestKeyInstallDir();
        if (!testKeyInstallDir.exists()) {
            testKeyInstallDir.mkdirs();
        }
        File pk8File = new File(testKeyInstallDir, "testkey.pk8");
        File x509File = new File(testKeyInstallDir, "testkey.x509");
        AssetUtils.copyAsset(context, "toolchain/testkey/testkey.pk8", pk8File);
        AssetUtils.copyAsset(context, "toolchain/testkey/testkey.x509", x509File);
    }

    private File getTestKeyInstallDir() {
        String resDirPath = Platform.getSystemPath().getPublicPath(PublicPath.RESOURCES);
        File testKeyDir = new File(resDirPath, "Android/testkey");
        return testKeyDir;
    }

    @Override
    public KeyStoreParams toStoreParams() {
        KeyStoreParams params = new KeyStoreParams();
        params.type = KeyType.X509;
        params.storePath = getTestKeyInstallDir() + File.separator + "testkey.pk8";
        params.keyAliasOrX509Path = getTestKeyInstallDir() + File.separator + "testkey.x509";
        return params;
    }
}
