package com.rapid.toolchain.android.apk;

import com.rapid.api.project.toolchain.android.apk.ApkGeneratingParams;
import com.rapid.api.project.toolchain.android.apk.ApkGenerator;
import com.rapid.api.project.toolchain.android.signer.KeyStoreParams;
import com.rapid.api.project.toolchain.android.signer.KeyType;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.ref.WeakReference;
import java.security.DigestOutputStream;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.Attributes;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import sun1.misc.BASE64Encoder;
import sun1.security.pkcs.ContentInfo;
import sun1.security.pkcs.PKCS7;
import sun1.security.pkcs.SignerInfo;
import sun1.security.x509.AlgorithmId;
import sun1.security.x509.X500Name;

/**
 * Apk生成+V1签名一体化的Apk生成器
 */
public class ApkGeneratorWithV1Signature implements ApkGenerator {
    private String CERT = "ANDROID";
    private List<X509Certificate> certs;
    private PrivateKey privateKey;
    private MessageDigest sha1;
    private final BASE64Encoder encoder = new BASE64Encoder();
    private final Set<String> entryNameSet = new HashSet<>();
    private WeakReference<OnExecutionCallback> callback = null;

    @Override
    public void generateApk(ApkGeneratingParams params, OnExecutionCallback callback) throws Exception {
        this.callback = new WeakReference<>(callback);
        initKey(params.keyStoreParams);
        JarOutputStream apkStream = new JarOutputStream(new FileOutputStream(params.apkOutputFile));
        ZipFile resApkFile = new ZipFile(params.resApkFile);
        Manifest manifest = new Manifest();
        Attributes attrs = manifest.getMainAttributes();
        attrs.putValue("Manifest-Version", "1.0");
        attrs.putValue("Created-By", "1.0 (Android SignApk)");

        Map<String, Attributes> entries = manifest.getEntries();
        addResFiles(apkStream, resApkFile, entries);
        addJavaResources(params.jarResDirs, apkStream, entries);
        addDex(params.dexFiles, apkStream, entries);
        addNativeLibs(params.nativeLibs, apkStream, entries);

        ZipEntry entry = new ZipEntry("META-INF/MANIFEST.MF");
        entry.setCompressedSize(-1);
        apkStream.putNextEntry(entry);
        manifest.write(apkStream);
        apkStream.flush();

        manifest = writeSf(manifest, apkStream);
        manifest.write(apkStream);
        writeKey(apkStream, manifest);
        apkStream.close();
        resApkFile.close();
    }

    private void initKey(KeyStoreParams param) throws Exception {
        if (param.type == KeyType.X509) {
            initKeyFromKeyFile(param.storePath, param.keyAliasOrX509Path);
        } else {
            initKeyFromKeyStore(param.storePath, param.type, param.keyAliasOrX509Path, param.storePassword, param.keyPassword);
        }
    }

    /**
     * 加载JKS/PKCS12自定义签名密钥
     *
     * @param keyPath       签名密钥路径
     * @param type          密钥类型
     * @param alias_or_cert 签名证书类型
     * @param storepass     别名密码
     * @param keypass       签名密码
     */
    private void initKeyFromKeyStore(String keyPath, KeyType type, String alias_or_cert, String storepass, String keypass) throws KeyStoreException, NoSuchAlgorithmException, IOException, CertificateException, UnrecoverableKeyException {
        String keyType;
        if (type == KeyType.JKS) {
            keyType = "JKS";
        } else {
            keyType = "PKCS12";
        }
        KeyStore store = KeyStore.getInstance(keyType);
        FileInputStream fos = new FileInputStream(keyPath);
        store.load(fos, storepass.toCharArray());
        if (alias_or_cert.equals("")) {
            Enumeration<String> aliases = store.aliases();
            while (aliases.hasMoreElements()) {
                keyType = aliases.nextElement();
                if (store.isKeyEntry(keyType)) {
                    alias_or_cert = keyType;
                    break;
                }
                alias_or_cert = keyType;
            }
        }
        if (store.isKeyEntry(alias_or_cert)) {
            CERT = alias_or_cert.toUpperCase();
            if (!keypass.equals("")) {
                storepass = keypass;
            }
            privateKey = (PrivateKey) store.getKey(alias_or_cert, storepass.toCharArray());
            for (Certificate certificate : store.getCertificateChain(alias_or_cert)) {
                certs.add((X509Certificate) certificate);
            }
            return;
        }
        fos.close();
        throw new IOException("别名'" + alias_or_cert + "'不是签名密钥");
    }

    private void initKeyFromKeyFile(String keyPath, String inputPath) throws IOException, InvalidKeySpecException, CertificateException, NoSuchAlgorithmException {
        initKeyFromKeyFile(new File(keyPath), new File(inputPath));
    }

    /**
     * 加载X509证书
     */
    private void initKeyFromKeyFile(File encodeKeyFile, File inputFile) throws NoSuchAlgorithmException, IOException, CertificateException, InvalidKeySpecException {
        privateKey = KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(readFully(encodeKeyFile)));
        FileInputStream fis = new FileInputStream(inputFile);
        certs.add((X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(fis));
        fis.close();
    }

    private byte[] readFully(File file) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            FileInputStream fis = new FileInputStream(file);
            copyStream(fis, bos);
            fis.close();
            bos.close();
            return bos.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void copyStream(InputStream is, OutputStream os) throws IOException {
        byte[] bytes = new byte[1024];
        while (true) {
            int read = is.read(bytes);
            if (read != -1) {
                os.write(bytes, 0, read);
            } else {
                return;
            }
        }
    }

    /**
     * 签名写入SF
     *
     * @param manifest manifest
     * @param jos      Jar输出流
     */
    private Manifest writeSf(Manifest manifest, JarOutputStream jos) throws IOException {
        Manifest mf = new Manifest();
        Attributes attrs = mf.getMainAttributes();
        attrs.putValue("Signature-Version", "1.0");
        attrs.putValue("Created-By", "1.0 (Android SignApk)");
        PrintStream ps = new PrintStream(new DigestOutputStream(new ByteArrayOutputStream(), sha1), true, "UTF-8");
        manifest.write(ps);
        ps.flush();
        attrs.putValue("SHA1-Digest-Manifest", encoder.encode(sha1.digest()));
        for (Map.Entry<String, Attributes> entry : manifest.getEntries().entrySet()) {
            ps.print("Name: " + entry.getKey() + "\r\n");
            for (Map.Entry<Object, Object> entry2 : entry.getValue().entrySet()) {
                ps.print(entry2.getKey() + ": " + entry2.getValue() + "\r\n");
            }
            ps.print("\r\n");
            ps.flush();
            Attributes shaAttrs = new Attributes();
            shaAttrs.putValue("SHA1-Digest", encoder.encode(sha1.digest()));
            mf.getEntries().put(entry.getKey(), shaAttrs);
        }
        ZipEntry entry = new ZipEntry("META-INF/" + CERT + ".SF");
        entry.setCompressedSize(-1);
        jos.putNextEntry(entry);
        ps.close();
        return mf;
    }

    private void writeKey(JarOutputStream jos, Manifest manifest) throws NoSuchAlgorithmException, InvalidKeyException, SignatureException, IOException {
        Signature signature = Signature.getInstance("SHA1withRSA");
        signature.initSign(privateKey);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        manifest.write(bos);
        signature.update(bos.toByteArray());
        ZipEntry entry = new ZipEntry("META-INF/" + CERT + "." + privateKey.getAlgorithm());
        entry.setCompressedSize(-1);
        jos.putNextEntry(entry);
        byte[] signBytes = signature.sign();
        try {
            SignerInfo info = new SignerInfo(new X500Name((certs.get(0)).getIssuerX500Principal().getName()), certs.get(0).getSerialNumber(), AlgorithmId.get("SHA-1"), AlgorithmId.get("RSA"), signBytes);
            new PKCS7(new AlgorithmId[]{AlgorithmId.get("SHA-1")}, new ContentInfo(ContentInfo.DATA_OID, null), certs.toArray(new X509Certificate[0]), new SignerInfo[]{info}).encodeSignedData(jos);
        } catch (Exception e) {
            e.printStackTrace();
            throw new IOException(e);
        } finally {
            bos.close();
        }
    }

    private void addResFiles(JarOutputStream jos, ZipFile file, Map<String, Attributes> entries) throws IOException {
        Enumeration<? extends ZipEntry> resEntries = file.entries();
        byte[] bytes = new byte[1024];
        while (resEntries.hasMoreElements()) {
            ZipEntry zipEntry = resEntries.nextElement();
            if (!zipEntry.isDirectory()) {
                ZipEntry zipEntry2 = new ZipEntry(zipEntry.getName());
                if (!zipEntry.getName().startsWith("res/raw*")) {
                    zipEntry2.setMethod(ZipEntry.DEFLATED);
                }
                zipEntry2.setCompressedSize(-1);
                InputStream is = file.getInputStream(zipEntry);
                jos.putNextEntry(zipEntry2);
                while (true) {
                    int read = is.read(bytes);
                    if (read == -1) {
                        break;
                    }
                    jos.write(bytes, 0, read);
                    sha1.update(bytes, 0, read);
                }
                jos.flush();
                Attributes attrs = new Attributes();
                attrs.putValue("SHA1-Digest", encoder.encode(sha1.digest()));
                entries.put(zipEntry.getName(), attrs);
                is.close();
            }
        }
    }

    private void addJavaResources(List<File> javaResDirs, JarOutputStream jos, Map<String, Attributes> entries) throws IOException {
        for (File javaResDir : javaResDirs) {
            try {
                addResourcesInternal(javaResDir.getPath() + File.separator, javaResDir, jos, entries);
            } catch (IOException e) {
                if (callback.get() != null) {
                    callback.get().onPrintLine(LogLevel.ERROR, e.getMessage());
                }
            }
        }
    }

    private void addResourcesInternal(String prefix, File file, JarOutputStream jos, Map<String, Attributes> entries) throws IOException {
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    addResourcesInternal(prefix, child, jos, entries);
                }
            }
        } else {
            String entryName = file.getPath().substring(prefix.length());
            if (entryNameSet.contains(entryName)) {
                if (callback.get() != null) {
                    callback.get().onPrintLine(LogLevel.WARNING,
                            "APK中已存在条目: " + entryName + ",文件: " + file.getPath() + "将不会被打包");
                }
            } else {
                byte[] data = readFully(file);
                ZipEntry zipEntry = new ZipEntry(entryName);
                zipEntry.setMethod(ZipEntry.DEFLATED);
                zipEntry.setCompressedSize(-1);
                jos.putNextEntry(zipEntry);
                jos.write(data);
                jos.flush();
                sha1.update(data);
                Attributes attrs = new Attributes();
                attrs.putValue("SHA1-Digest", encoder.encode(sha1.digest()));
                entries.put(entryName, attrs);
                entryNameSet.add(entryName);
            }
        }
    }

    private void addDex(List<File> dexFiles, JarOutputStream jos, Map<String, Attributes> entries) throws IOException {
        if (dexFiles != null) {
            for (File dexFile : dexFiles) {
                byte[] dexData = readFully(dexFile);
                String dexName = dexFile.getName();
                ZipEntry entry = new ZipEntry(dexName);
                entry.setCompressedSize(-1);
                entry.setMethod(ZipEntry.DEFLATED);
                jos.putNextEntry(entry);
                jos.write(dexData);
                sha1.update(dexData);
                Attributes attrs = new Attributes();
                attrs.putValue("SHA1-Digest", encoder.encode(sha1.digest()));
                entries.put(dexName, attrs);
            }
        }
    }

    private void addNativeLibs(Map<String, List<File>> nativeLibs, JarOutputStream stream, Map<String, Attributes> entries) throws IOException {
        for (Map.Entry<String, List<File>> entry : nativeLibs.entrySet()) {
            String architecture = entry.getKey();
            List<File> soFiles = entry.getValue();
            for (File soFile : soFiles) {
                addNativeLibInternal(architecture, soFile, stream, entries);
            }
        }
    }

    private void addNativeLibInternal(String architecture, File soFile, JarOutputStream stream, Map<String, Attributes> entries) throws IOException {
        FileInputStream fis = new FileInputStream(soFile);
        String libName = "lib" + File.separator + architecture + File.separator + soFile.getName();
        ZipEntry entry = new ZipEntry(libName);
        entry.setMethod(ZipEntry.DEFLATED);
        entry.setCompressedSize(-1);
        stream.putNextEntry(entry);
        byte[] data = new byte[fis.available()];
        while (true) {
            int read = fis.read(data);
            if (read == -1) {
                break;
            }
            stream.write(data, 0, read);
            sha1.update(data, 0, read);
        }
        stream.flush();
        Attributes attrs = new Attributes();
        attrs.putValue("SHA1-Digest", encoder.encode(sha1.digest()));
        entries.put(libName, attrs);
        fis.close();
    }
}
