package com.rapid.util.crypto;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;

/**
 * RSA密钥对
 *
 * @author ChaoYuan
 */
public class RSAKeyPair {
    private final KeyPair keyPair;

    public RSAKeyPair(int keySize) {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(keySize);
            this.keyPair = keyPairGenerator.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public String getPrivateKey() {
        return CryptoUtils.base64EncodeToString(keyPair.getPrivate().getEncoded());
    }

    public String getPublicKey() {
        return CryptoUtils.base64EncodeToString(keyPair.getPublic().getEncoded());
    }
}
