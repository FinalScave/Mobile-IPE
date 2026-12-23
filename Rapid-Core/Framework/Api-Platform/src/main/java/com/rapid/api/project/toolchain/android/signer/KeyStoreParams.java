package com.rapid.api.project.toolchain.android.signer;

public class KeyStoreParams {
    /**
     * 密钥类型
     */
    public KeyType type;
    /**
     * 证书储存路径
     */
    public String storePath;
    /**
     * 别名或X509证书路径
     */
    public String keyAliasOrX509Path;
    /**
     * 密码
     */
    public String keyPassword;
    /**
     * 储存密码
     */
    public String storePassword;
}
