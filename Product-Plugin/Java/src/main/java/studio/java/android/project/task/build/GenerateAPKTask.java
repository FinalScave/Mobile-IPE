package studio.java.android.project.task.build;

import android.annotation.SuppressLint;

import com.rapid.api.Platform;
import com.rapid.api.framework.ServiceKeys;
import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.project.Project;
import com.rapid.api.project.ProjectVariant;
import com.rapid.api.project.task.Task;
import com.rapid.api.project.task.TaskState;
import com.rapid.api.project.task.exception.TaskInterruptError;
import com.rapid.api.project.toolchain.Tool;
import com.rapid.api.project.toolchain.android.signer.ApkSigner;
import com.rapid.api.project.toolchain.android.signer.KeyType;
import com.rapid.framework.data.SharedPreferences;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.toolchain.android.signer.KeyGenParams;
import com.rapid.api.project.toolchain.android.signer.KeyStoreParams;
import com.rapid.util.file.FileUtils;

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
import java.util.List;
import java.util.Map;
import java.util.jar.Attributes;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import studio.java.android.project.task.AndroidTask;
import studio.java.android.project.task.dex.MergeDexWithD8Task;
import studio.java.android.project.task.merge.MergeJavaResourcesTask;
import studio.java.android.project.task.merge.MergeNativeLibTask;
import studio.java.android.project.task.resources.LinkResourcesTask;
import studio.java.base.util.ToolchainUtils;
import studio.java.setting.JavaSeriesSettingsBuilder;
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
public class GenerateAPKTask extends AndroidTask {
    public final static String ID = "generateApk";
    public final static String NAME = "生成APK";

    private String CERT = "ANDROID";
    private List<X509Certificate> certs;
    private PrivateKey privateKey;
    private MessageDigest sha1;
    private final BASE64Encoder encoder = new BASE64Encoder();
    private File apkFile;

    static {
        Security.addProvider(new JavaProvider());
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    public File getApkFile() {
        return apkFile;
    }

    @Override
    public void prepare(Project project, ProjectVariant variant, Logger logger) {
        super.prepare(project, variant, logger);
        this.apkFile = new File(getOutputPath(project.getName() + ".apk"));
        Task mergeDexTask = this.project.getTasks().getTask(MergeDexWithD8Task.ID);
        File mergedDexDir = new File(mergeDexTask.getIntermediatePath());
        File[] dexFiles = mergedDexDir.listFiles();
        if (dexFiles == null || dexFiles.length == 0) {
            setState(TaskState.PREPARE);
        } else {
            if (!apkFile.exists()) {
                setState(TaskState.PREPARE);
                return;
            }
            for (File dexFile : dexFiles) {
                if (apkFile.lastModified() < dexFile.lastModified()) {
                    setState(TaskState.PREPARE);
                    return;
                }
            }
            Task linkResourcesTask = this.project.getTasks().getTask(LinkResourcesTask.ID);
            String resApkPath = linkResourcesTask.getIntermediatePath(LinkResourcesTask.RES_APK_NAME);
            File resApkFile = new File(resApkPath);
            if (resApkFile.lastModified() > apkFile.lastModified()) {
                setState(TaskState.PREPARE);
                return;
            }
            setState(TaskState.UP_TO_DATE);
        }
    }

    @Override
    public void execute() throws TaskInterruptError {
        try {
            this.certs = new ArrayList<>();
            this.sha1 = MessageDigest.getInstance("SHA-1");
            KeyStoreParams storeParams;
            SharedPreferences sharedPreferences = Platform.getSharedPreferences();
            JSONObject object = sharedPreferences.getJSONObject(JavaSeriesSettingsBuilder.KEY);
            if (object != null && variant != ProjectVariant.DEBUG) {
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
            try {
                build();
                logger.info("已生成APK至..."
                        + FileUtils.relativePath(apkFile, project.getProjectDir()));
            } catch (Exception e) {
                throw new RuntimeException("生成APK失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private void build() throws Exception {
        JarOutputStream apkStream = new JarOutputStream(new FileOutputStream(apkFile));
        Manifest manifest = new Manifest();
        Attributes attrs = manifest.getMainAttributes();
        attrs.putValue("Manifest-Version", "1.0");
        attrs.putValue("Created-By", "1.0 (Qiplat SignApk)");
        addAndroidResFiles(apkStream, manifest.getEntries());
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
    }

    /**
     * 签名写入SF文件
     *
     * @param manifest manifest
     * @param jos      Jar输出流
     */
    private Manifest writeSf(Manifest manifest, JarOutputStream jos) throws IOException {
        Manifest mf = new Manifest();
        Attributes attrs = mf.getMainAttributes();
        attrs.putValue("Signature-Version", "1.0");
        attrs.putValue("Created-By", "1.0 (Qiplat SignApk)");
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

    private void addAndroidResFiles(JarOutputStream jos, Map<String, Attributes> map) throws IOException {
        Task linkResourcesTask = this.project.getTasks().getTask(LinkResourcesTask.ID);
        String resApkPath = linkResourcesTask.getIntermediatePath(LinkResourcesTask.RES_APK_NAME);
        ZipFile resApkFile = new ZipFile(resApkPath);
        Enumeration<? extends ZipEntry> entries = resApkFile.entries();
        byte[] bytes = new byte[1024];
        while (entries.hasMoreElements()) {
            ZipEntry resEntry = entries.nextElement();
            if (!resEntry.isDirectory()) {
                ZipEntry apkEntry = new ZipEntry(resEntry.getName());
                if (!resEntry.getName().startsWith("res/raw*")) {
                    apkEntry.setMethod(ZipEntry.DEFLATED);
                }
                apkEntry.setCompressedSize(-1);
                InputStream is = resApkFile.getInputStream(resEntry);
                jos.putNextEntry(apkEntry);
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
        resApkFile.close();
    }

    private void addJavaResources(JarOutputStream jos, Map<String, Attributes> map) throws IOException {
        Task mergeResourcesTask = project.getTasks().getTask(MergeJavaResourcesTask.ID);
        String resourcesJarPath = mergeResourcesTask.getIntermediatePath(MergeJavaResourcesTask.RESOURCES_JAR);
        File jarFile = new File(resourcesJarPath);
        if (!jarFile.exists()) {
            return;
        }
        ZipFile resourcesJarFile = new ZipFile(jarFile);
        Enumeration<? extends ZipEntry> entries = resourcesJarFile.entries();
        byte[] bytes = new byte[1024];
        while (entries.hasMoreElements()) {
            ZipEntry resEntry = entries.nextElement();
            if (!resEntry.isDirectory()) {
                ZipEntry apkEntry = new ZipEntry(resEntry.getName());
                apkEntry.setCompressedSize(-1);
                InputStream is = resourcesJarFile.getInputStream(resEntry);
                jos.putNextEntry(apkEntry);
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
        resourcesJarFile.close();
    }

    private void addDex(JarOutputStream jos, Map<String, Attributes> map) throws IOException {
        Task task = project.getTasks().getTask(MergeDexWithD8Task.ID);
        File dexDir = new File(task.getIntermediatePath());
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
        Task task = project.getTasks().getTask(MergeNativeLibTask.ID);
        String intermediatePath = task.getIntermediatePath();
        File nativeDir = new File(intermediatePath);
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
     * @param keyPath   签名密钥路径
     * @param type      密钥类型
     * @param alias     签名证书类型
     * @param storepass 别名密码
     * @param keypass   签名密码
     */
    private void initKeyFromKeyStore(String keyPath, KeyType type, String alias, String storepass, String keypass) throws KeyStoreException, NoSuchAlgorithmException, IOException, CertificateException, UnrecoverableKeyException {
        String keyType;
        if (type == KeyType.JKS) {
            keyType = "JKS";
        } else {
            keyType = "PKCS12";
        }
        KeyStore store = KeyStore.getInstance(keyType);
        FileInputStream fos = new FileInputStream(keyPath);
        store.load(fos, storepass.toCharArray());
        if (alias.equals("")) {
            Enumeration<String> aliases = store.aliases();
            while (aliases.hasMoreElements()) {
                keyType = aliases.nextElement();
                if (store.isKeyEntry(keyType)) {
                    alias = keyType;
                    break;
                }
                alias = keyType;
            }
        }
        if (store.isKeyEntry(alias)) {
            CERT = alias.toUpperCase();
            if (!keypass.equals("")) {
                storepass = keypass;
            }
            privateKey = (PrivateKey) store.getKey(alias, storepass.toCharArray());
            for (Certificate certificate : store.getCertificateChain(alias)) {
                certs.add((X509Certificate) certificate);
            }
            return;
        }
        fos.close();
        throw new IOException("别名'" + alias + "'不是签名密钥");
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
