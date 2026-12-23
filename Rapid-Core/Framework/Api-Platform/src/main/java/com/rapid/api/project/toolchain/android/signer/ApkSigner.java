package com.rapid.api.project.toolchain.android.signer;

import com.rapid.api.project.toolchain.Installable;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.framework.data.Property;

/**
 * Created by Scave on 2024/12/9
 * Apk签名工具链组件
 */
public interface ApkSigner extends Tool, Installable {
    /**
     * 测试用的Key
     */
    Property<TestKey> testKey();

    /**
     * 生成签名证书
     * @param params 签名证书生成参数
     */
    void generateKey(KeyGenParams params) throws Exception;

    /**
     * 对Apk进行签名
     * @param storeParams 签名证书
     * @param apkInputPath Apk路径
     * @param apkOutputPath 签名的Apk输出路径
     */
    void signApk(KeyStoreParams storeParams, String apkInputPath, String apkOutputPath) throws Throwable;
}
