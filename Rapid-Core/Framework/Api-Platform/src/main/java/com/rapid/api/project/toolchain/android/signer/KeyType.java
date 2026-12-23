package com.rapid.api.project.toolchain.android.signer;

public enum KeyType {
    JKS(0), PKCS12(1), X509(2), UNKNOWN(-1);
    public final int value;

    KeyType(int value) {
        this.value = value;
    }

    public static KeyType fromValue(int i) {
        if (i == 0) {
            return JKS;
        } else if (i == 1) {
            return PKCS12;
        } else if (i == 2) {
            return X509;
        }
        return UNKNOWN;
    }
}