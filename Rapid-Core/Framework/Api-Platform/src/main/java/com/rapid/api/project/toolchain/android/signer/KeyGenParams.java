package com.rapid.api.project.toolchain.android.signer;

public class KeyGenParams {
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
    public String keyAlias;
    /**
     * 储存密码
     */
    public char[] storePassword;
    /**
     * 密码
     */
    public char[] keyPassword;
    /**
     * 储存日期
     */
    public long days;
    /**
     * 名字或姓氏
     */
    public String commonName;
    /**
     * 城市名称
     */
    public String localityName;
    /**
     * 组织名称
     */
    public String organizationName;
    /**
     * 组织单位
     */
    public String organizationUnit;
    /**
     * 省/市/自治区
     */
    public String stateName;
    /**
     * 国家代码(如:CN)
     */
    public String country;
}
