package cn.tiecode.android.project.task.gen;

import android.annotation.SuppressLint;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.signer.ApkSigner;
import com.rapid.api.project.toolchain.android.signer.KeyType;
import com.rapid.util.file.FileUtils;
import com.rapid.framework.data.SharedPreferences;
import com.rapid.api.project.toolchain.android.signer.KeyStoreParams;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.security.DigestOutputStream;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Security;
import java.security.Signature;
import java.security.SignatureException;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.ArrayList;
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

import cn.tiecode.android.project.TiecodeAppProject;
import cn.tiecode.android.project.task.CacheName;
import cn.tiecode.android.project.task.TiecodeAppTask;
import cn.tiecode.android.project.task.compile.AndroidCompileWithTiecodecTask;
import cn.tiecode.android.project.task.dex.MergeDexWithD8Task;
import cn.tiecode.android.project.task.jar.ExtractJarResTask;
import cn.tiecode.android.project.task.resources.LinkAppResourcesTask;
import cn.tiecode.foundation.task.DependOnTasks;
import sun1.misc.BASE64Encoder;
import sun1.security.pkcs.ContentInfo;
import sun1.security.pkcs.PKCS7;
import sun1.security.pkcs.SignerInfo;
import sun1.security.provider.JavaProvider;
import sun1.security.x509.AlgorithmId;
import sun1.security.x509.X500Name;

/**
 * 生成APK任务
 */
@DependOnTasks({
        LinkAppResourcesTask.class,
        ExtractJarResTask.class,
        MergeDexWithD8Task.class
})
public class GenAPKTask extends TiecodeAppTask {
    public final static String ID = "generateApk";
    public final static String NAME = "生成APK";

    private String CERT = "ANDROID";
    private List<X509Certificate> certs;
    private PrivateKey privateKey;
    private MessageDigest sha1;
    private final BASE64Encoder encoder = new BASE64Encoder();
    private File apkFile;
    private final Set<String> entryNameSet = new HashSet<>();

    static {
        Security.addProvider(new JavaProvider());
    }

    public GenAPKTask(ToolchainService tools) {
        super(tools);
    }

    public File getApkFile() {
        return apkFile;
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
        entryNameSet.clear();
    }

    @Override
    public void execute() throws TaskInterruptError {
        try {
            certs = new ArrayList<>();
            sha1 = MessageDigest.getInstance("SHA-1");
            KeyStoreParams storeParams;
            SharedPreferences sharedPreferences = Platform.getSharedPreferences();
            JSONObject object = sharedPreferences.getJSONObject("TIEAPP_SIGN_KEY");
            if (object != null && variant == ProjectVariant.RELEASE) {
                storeParams = new KeyStoreParams();
                storeParams.type = KeyType.fromValue(object.getInt("type"));
                storeParams.storePath = object.getString("path");
                storeParams.keyAliasOrX509Path = object.getString("alias");
                storeParams.keyPassword = object.getString("pass");
                storeParams.storePassword = object.getString("storePass");
            } else {
                ApkSigner apkSigner = getTool(Tool.APK_SIGNER);
                if (!apkSigner.isInstalled(Platform.getApplicationContext())) {
                    logger.info("安装测试签名证书...");
                    try {
                        apkSigner.install(Platform.getApplicationContext());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                storeParams = getTool(Tool.APK_SIGNER).testKey().get().toStoreParams();
            }
            initKey(storeParams);
            if (!build()) {
                throw new RuntimeException("生成APK失败");
            } else {
                logger.info("已生成APK至..."
                        + FileUtils.relativePath(apkFile, project.getProjectDir()));
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    /**
     * 生成apk
     */
    private boolean build() {
        try {
            String resApkPath = project.getTasks().getTask(LinkAppResourcesTask.ID)
                    .getIntermediatePath(LinkAppResourcesTask.RES_APK_NAME);
            this.apkFile = new File(getOutputPath(project.getName() + ".apk"));
            JarOutputStream apkStream = new JarOutputStream(new FileOutputStream(apkFile));
            ZipFile resApkFile = new ZipFile(resApkPath);
            Manifest manifest = new Manifest();
            Attributes attrs = manifest.getMainAttributes();
            attrs.putValue("Manifest-Version", "1.0");
            attrs.putValue("Created-By", "1.0 (Android SignApk)");
            addResFiles(apkStream, resApkFile, manifest.getEntries());
            addJavaResources(apkStream, manifest.getEntries());
            addDex(apkStream, manifest.getEntries());
            addNativeLibs(apkStream, manifest);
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
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.getMessage());
            return false;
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

    private void addResFiles(JarOutputStream jos, ZipFile file, Map<String, Attributes> map) throws IOException {
        Enumeration<? extends ZipEntry> entries = file.entries();
        byte[] bytes = new byte[1024];
        while (entries.hasMoreElements()) {
            ZipEntry resEntry = entries.nextElement();
            if (!resEntry.isDirectory()) {
                ZipEntry newEntry = new ZipEntry(resEntry.getName());
                if (resEntry.getMethod() == ZipEntry.STORED) {
                    newEntry.setMethod(ZipEntry.STORED);
                    newEntry.setSize(resEntry.getSize());
                    newEntry.setCompressedSize(resEntry.getCompressedSize());
                    newEntry.setCrc(resEntry.getCrc());
                } else {
                    newEntry.setMethod(ZipEntry.DEFLATED);
                    newEntry.setCompressedSize(-1);
                }
                InputStream is = file.getInputStream(resEntry);
                jos.putNextEntry(newEntry);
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
                map.put(resEntry.getName(), attrs);
                is.close();
            }
        }
    }

    private void addJavaResources(JarOutputStream jos, Map<String, Attributes> map) throws IOException {
        String extractJarPath = project.getTasks().getTask(ExtractJarResTask.ID).getIntermediatePath();
        walkJars(jarFile -> {
            String dirName = CacheName.get(jarFile.getPath());
            File dir = new File(extractJarPath, dirName);
            if (dir.exists()) {
                try {
                    addResourcesInternal(dir.getPath() + File.separator, dir, jos, map);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }

    private void addResourcesInternal(String prefix, File file, JarOutputStream jos, Map<String, Attributes> map) throws IOException {
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    addResourcesInternal(prefix, child, jos, map);
                }
            }
        } else {
            String entryName = file.getPath().substring(prefix.length());
            if (entryNameSet.contains(entryName)) {
                logger.warning("APK中已存在条目: " + entryName + ",文件: " + file.getPath() + "将不会被打包");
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
                map.put(entryName, attrs);
                entryNameSet.add(entryName);
            }
        }
    }

    private void addDex(JarOutputStream jos, Map<String, Attributes> map) throws IOException {
        String dexDirPath = project.getTasks().getTask(MergeDexWithD8Task.ID).getIntermediatePath();
        File dexDir = new File(dexDirPath);
        File[] dexFiles = dexDir.listFiles();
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
                map.put(dexName, attrs);
            }
        }
    }

    /**
     * 复制.so库
     *
     * @param stream jar输出流
     */
    @SuppressLint("WrongConstant")
    private void addNativeLibs(JarOutputStream stream, Manifest manifest) throws IOException {
        String jniLibsPath = project.getTasks().getTask(AndroidCompileWithTiecodecTask.ID)
                .getIntermediatePath(TiecodeAppProject.TARGET_DIR_JNI_LIBS);
        File nativeDir = new File(jniLibsPath);
        File[] files = nativeDir.listFiles();
        if (files != null) {
            for (File file : files) {
                addNativeLibsInternal(file.getName() + File.separator, file, stream, manifest);
            }
        }
    }

    private void addNativeLibsInternal(String prefix, File file, JarOutputStream stream, Manifest manifest) throws IOException {
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    addNativeLibsInternal(prefix, child, stream, manifest);
                }
            }
        } else {
            FileInputStream fis = new FileInputStream(file);
            String libName = "lib" + File.separator + prefix + file.getName();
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
            manifest.getEntries().put(libName, attrs);
            fis.close();
        }
    }

    /**
     * 复制流
     *
     * @param is 输入流
     * @param os 输出流
     */
    public void copy(InputStream is, OutputStream os) throws IOException {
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

    private byte[] readFully(File file) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            FileInputStream fis = new FileInputStream(file);
            copy(fis, bos);
            fis.close();
            bos.close();
            return bos.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 初始化密钥
     *
     * @param param KeystorePreference.KeyStoreParam实体
     * @throws Exception 异常
     */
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

    /**
     * 加载X509证书
     */
    private void initKeyFromKeyFile(String keyPath, String inputPath) throws IOException, InvalidKeySpecException, CertificateException, NoSuchAlgorithmException {
        initKeyFromKeyFile(new File(keyPath), new File(inputPath));
    }

    private void initKeyFromKeyFile(File encodeKeyFile, File inputFile) throws NoSuchAlgorithmException, IOException, CertificateException, InvalidKeySpecException {
        privateKey = KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(readFully(encodeKeyFile)));
        FileInputStream fis = new FileInputStream(inputFile);
        certs.add((X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(fis));
        fis.close();
    }
}
