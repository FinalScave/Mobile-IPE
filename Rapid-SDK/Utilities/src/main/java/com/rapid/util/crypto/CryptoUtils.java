package com.rapid.util.crypto;

import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * 加解密工具类
 *
 * @author ChaoYuan
 */
public final class CryptoUtils {
    // BASE64编码集
    private final static String BASE64_ENCODING_SET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";

    public static String md5(String content) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
            return new BigInteger(1, md.digest(bytes)).toString();
        } catch (NoSuchAlgorithmException e) {
            return content;
        }
    }

    public static String sha1(String content) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA");
            byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
            return new BigInteger(1, md.digest(bytes)).toString();
        } catch (NoSuchAlgorithmException e) {
            return content;
        }
    }

    public static String sha256(String content) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
            return new BigInteger(1, md.digest(bytes)).toString();
        } catch (NoSuchAlgorithmException e) {
            return content;
        }
    }

    public static String base64EncodeToString(String content) {
        return base64EncodeToString(content.getBytes(StandardCharsets.UTF_8));
    }

    public static String base64EncodeToString(byte[] bytes) {
        String binaryStr = new BigInteger(1, bytes).toString(2);
        StringBuilder sb = new StringBuilder(binaryStr);
        while (sb.length() % 8 != 0) {
            sb.insert(0, '0');
        }
        int addCount = 0;
        while (sb.length() % 24 != 0) {
            sb.append('0');
            addCount++;
        }
        StringBuilder result = new StringBuilder();
        for (int i = 0; i <= sb.length() - 6; i += 6) {
            int index = Integer.parseInt(sb.substring(i, i + 6), 2);
            if (index == 0 && i >= sb.length() - addCount) {
                result.append('=');
            } else {
                result.append(BASE64_ENCODING_SET.charAt(index));
            }
        }
        return result.toString();
    }

    public static String base64DecodeToString(String content) {
        return new String(base64Decode(content), StandardCharsets.UTF_8);
    }

    public static byte[] base64Decode(String content) {
        StringBuilder binarySb = new StringBuilder();
        for (char c : content.toCharArray()) {
            if (c != '=') {
                StringBuilder binary = new StringBuilder(Integer.toBinaryString(BASE64_ENCODING_SET.indexOf(c)));
                while (binary.length() < 6) {
                    binary.insert(0, '0');
                }
                binarySb.append(binary);
            }
        }
        int len = binarySb.length();
        String binaryStr = binarySb.substring(0, len - len % 8);
        byte[] bytes = new byte[len >> 3];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) Integer.parseInt(binaryStr.substring(i << 3, (i << 3) + 8), 2);
        }
        return bytes;
    }

    public static String urlEncode(String content) {
        try {
            return URLEncoder.encode(content, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }

    public static String urlDecode(String content) {
        try {
            return URLDecoder.decode(content, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }

    public static String ucs2Encode(String content) {
        StringBuilder sb = new StringBuilder();
        int len = content.length();
        for (int i = 0; i < len; i++) {
            String hex = Integer.toHexString(content.charAt(i));
            int padding = 4 - hex.length();
            sb.append("\\u");
            for (int j = 0; j < padding; j++) {
                sb.append('0');
            }
            sb.append(hex);
        }
        return sb.toString();
    }

    public static String ucs2Decode(String content) {
        StringBuilder sb = new StringBuilder();
        int len = content.length();
        for (int i = 0; i < len; i++) {
            if (i + 5 < len && content.charAt(i) == '\\' && content.charAt(i + 1) == 'u') {
                int start = i + 2, end = start;
                while (content.charAt(end) == '0') {
                    end++;
                }
                try {
                    String hex = content.substring(start, start + 4);
                    int code = Integer.parseInt(hex, 16);
                    sb.append((char) code);
                    i += 5;
                } catch (Exception e) {
                    sb.append(content.charAt(i));
                }
            } else {
                sb.append(content.charAt(i));
            }
        }
        return sb.toString();
    }

    @SuppressWarnings("GetInstance")
    public static String desEncrypt(String content, String key) {
        byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        keyBytes = Arrays.copyOf(keyBytes, 8);
        try {
            Cipher cipher = Cipher.getInstance("DES");
            DESKeySpec dks = new DESKeySpec(keyBytes);
            SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("DES");
            SecretKey secretKey = keyFactory.generateSecret(dks);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            return base64EncodeToString(cipher.doFinal(contentBytes));
        } catch (Exception e) {
            return content;
        }
    }

    @SuppressWarnings("GetInstance")
    public static String desDecrypt(String content, String key) {
        byte[] contentBytes = base64Decode(content);
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        keyBytes = Arrays.copyOf(keyBytes, 8);
        try {
            Cipher cipher = Cipher.getInstance("DES");
            DESKeySpec dks = new DESKeySpec(keyBytes);
            SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("DES");
            SecretKey secretKey = keyFactory.generateSecret(dks);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            return new String(cipher.doFinal(contentBytes), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    public static String rc4Encrypt(String content, String key) {
        byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        try {
            Cipher cipher = Cipher.getInstance("RC4");
            SecretKey secretKey = new SecretKeySpec(keyBytes, "RC4");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            return base64EncodeToString(cipher.doFinal(contentBytes));
        } catch (Exception e) {
            return content;
        }
    }

    public static String rc4Decrypt(String content, String key) {
        byte[] contentBytes = base64Decode(content);
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        try {
            Cipher cipher = Cipher.getInstance("RC4");
            SecretKey secretKey = new SecretKeySpec(keyBytes, "RC4");
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            return new String(cipher.doFinal(contentBytes), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    @SuppressWarnings("GetInstance")
    public static String aesEncrypt(String content, String key) {
        byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        int keyLen = keyBytes.length;
        if (keyLen <= 16) {
            keyLen = 16;
        } else if (keyLen <= 24) {
            keyLen = 24;
        } else {
            keyLen = 32;
        }
        keyBytes = Arrays.copyOf(keyBytes, keyLen);
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS7Padding");
            SecretKey secretKey = new SecretKeySpec(keyBytes, "AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            return base64EncodeToString(cipher.doFinal(contentBytes));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("GetInstance")
    public static String aesDecrypt(String content, String key) {
        byte[] contentBytes = base64Decode(content);
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        int keyLen = keyBytes.length;
        if (keyLen <= 16) {
            keyLen = 16;
        } else if (keyLen <= 24) {
            keyLen = 24;
        } else {
            keyLen = 32;
        }
        keyBytes = Arrays.copyOf(keyBytes, keyLen);
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS7Padding");
            SecretKey secretKey = new SecretKeySpec(keyBytes, "AES");
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            return new String(cipher.doFinal(contentBytes), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String rsaEncrypt(String content, String publicKey) {
        byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
        byte[] keyBytes = base64Decode(publicKey);
        try {
            Cipher cipher = Cipher.getInstance("RSA");
            PublicKey publicKey0 = KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(keyBytes));
            cipher.init(Cipher.ENCRYPT_MODE, publicKey0);
            return base64EncodeToString(cipher.doFinal(contentBytes));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String rsaDecrypt(String content, String privateKey) {
        byte[] contentBytes = base64Decode(content);
        byte[] keyBytes = base64Decode(privateKey);
        try {
            Cipher cipher = Cipher.getInstance("RSA");
            PrivateKey privateKey0 = KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
            cipher.init(Cipher.DECRYPT_MODE, privateKey0);
            return new String(cipher.doFinal(contentBytes), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String hexEncode(String content) {
        String digits = "0123456789ABCDEF";
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        int len = bytes.length;
        char[] chars = new char[len << 1];
        for (int i = 0; i < len; i++) {
            int value = bytes[i] & 0xff;
            int index = i << 1;
            chars[index] = digits.charAt(value >> 4);
            chars[index + 1] = digits.charAt(bytes[i] & 0x0f);
        }
        return new String(chars);
    }

    public static String hexDecode(String content) {
        int len = content.length();
        byte[] bytes = new byte[len >> 1];
        for (int i = 0; i < len; i += 2) {
            int digit1 = Character.digit(content.charAt(i), 16) << 4;
            int digit2 = Character.digit(content.charAt(i + 1), 16);
            bytes[i >> 1] = (byte) (digit1 + digit2);
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public static String binaryEncode(String content) {
        BigInteger bigInteger = new BigInteger(1, content.getBytes(StandardCharsets.UTF_8));
        StringBuilder binaryStr = new StringBuilder(bigInteger.toString(2));
        while (binaryStr.length() % 8 != 0) {
            binaryStr.insert(0, '0');
        }
        return binaryStr.toString();
    }

    public static String binaryDecode(String content) {
        int len = content.length();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i += 8) {
            int value = Integer.parseInt(content.substring(i, i + 8), 2);
            sb.append((char) value);
        }
        return sb.toString();
    }
}
