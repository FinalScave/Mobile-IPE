package com.rapid.util.crypto;

import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

/**
 * 加解密工具类
 *
 * @author Scave
 */
public class SecurityUtils {

    private static final Map<String, String> cache = new HashMap<>();

    /**
     * SHA摘要计算
     */
    public static String SHA(String inStr) {
        if (cache.containsKey(inStr)) {
            return cache.get(inStr);
        } else {
            MessageDigest sha = null;
            try {
                sha = MessageDigest.getInstance("SHA");
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
            byte[] byteArray = inStr.getBytes(StandardCharsets.UTF_8);
            byte[] md5Bytes = sha.digest(byteArray);
            StringBuilder hexValue = new StringBuilder();
            for (byte md5Byte : md5Bytes) {
                int val = ((int) md5Byte) & 0xff;
                if (val < 16) {
                    hexValue.append("0");
                }
                hexValue.append(Integer.toHexString(val));
            }
            String result = hexValue.toString();
            cache.put(inStr, result);
            return result;
        }
    }

    /**
     * 取文本MD5值
     *
     * @return 返回MD5值文本
     */
    public static String MD5(String text) {
        BigInteger result = null;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] byteArray = text.getBytes(StandardCharsets.UTF_8);
            md.update(byteArray);
            byte[] b = md.digest();
            result = new BigInteger(1, b);
            String r = result.toString(16);
            return r;
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return "";
        }
    }

    /**
     * 取文件路径MD5值
     *
     * @return 返回文件MD5值文本
     */
    public static String getPathMD5(String filepath) {
        if (cache.containsKey(filepath)) {
            return cache.get(filepath);
        } else {
            BigInteger result = null;
            try {
                MessageDigest md = MessageDigest.getInstance("MD5");
                byte[] byteArray = filepath.getBytes(StandardCharsets.UTF_8);
                md.update(byteArray);
                byte[] b = md.digest();
                result = new BigInteger(1, b);
                String r = result.toString(16);
                cache.put(filepath, r);
                return r;
            } catch (NoSuchAlgorithmException e) {
                e.printStackTrace();
                return FileUtils.getFileName(filepath);
            }
        }
    }

    /**
     * 根据文件的路径和时间戳生成MD5
     * 1.按照 路径 + "_" + 时间戳 的拼接方式，生成字符串以计算MD5
     * 2.lastModified时间戳或者文件不存在的，按照 0 处理
     *
     * @param file 目标文件
     * @return 对应MD5特征码，若出现异常则返回 文件名 + "_" + 时间戳
     */
    public static String getPathAndTimeMD5(File file) {
        String str = file.getPath() + "_" + file.lastModified();
        if (cache.containsKey(str)) {
            return cache.get(str);
        } else {
            BigInteger result = null;
            try {
                MessageDigest md = MessageDigest.getInstance("MD5");
                byte[] byteArray = str.getBytes(StandardCharsets.UTF_8);
                md.update(byteArray);
                byte[] b = md.digest();
                result = new BigInteger(1, b);
                String r = result.toString(16);
                cache.put(str, r);
                return r;
            } catch (NoSuchAlgorithmException e) {
                e.printStackTrace();
                return FileUtils.getFileName(str) + "_" + file.lastModified();
            }
        }
    }

    /**
     * 取文件MD5值
     *
     * @param file 欲取md5值文件
     * @return 返回文件MD5值文本
     */
    public static String getFileMD5(File file) {
        BigInteger result = null;
        try {
            byte[] buffer = new byte[8192];
            int len;
            MessageDigest md = MessageDigest.getInstance("MD5");
            FileInputStream fis = new FileInputStream(file);
            while ((len = fis.read(buffer)) != -1) {
                md.update(buffer, 0, len);
            }
            fis.close();
            byte[] b = md.digest();
            result = new BigInteger(1, b);
            return result.toString(16);
        } catch (NoSuchAlgorithmException | IOException e) {
            e.printStackTrace();
            return file.getName();
        }
    }

    /**
     * 取输入流MD5值，不会关闭输入流
     *
     * @param inputStream 输入流
     * @return 返回MD5值文本
     */
    public static String getStreamMD5(InputStream inputStream) throws IOException {
        try {
            byte[] buffer = new byte[8192];
            int len;
            MessageDigest md = MessageDigest.getInstance("MD5");
            while ((len = inputStream.read(buffer)) != -1) {
                md.update(buffer, 0, len);
            }
            return new BigInteger(1, md.digest()).toString(16);
        } catch (NoSuchAlgorithmException e) {
            throw new IOException(e);
        }
    }
}
