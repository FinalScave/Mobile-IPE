package com.rapid.toolchain.android.signer;

import com.rapid.api.project.toolchain.android.signer.KeyGenParams;
import com.rapid.api.project.toolchain.android.signer.KeyType;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Security;
import java.security.SignatureException;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Date;
import java.util.Random;

import sun1.misc.BASE64Encoder;
import sun1.security.provider.JavaProvider;
import sun1.security.x509.AlgorithmId;
import sun1.security.x509.CertificateAlgorithmId;
import sun1.security.x509.CertificateExtensions;
import sun1.security.x509.CertificateIssuerName;
import sun1.security.x509.CertificateSerialNumber;
import sun1.security.x509.CertificateSubjectName;
import sun1.security.x509.CertificateValidity;
import sun1.security.x509.CertificateVersion;
import sun1.security.x509.CertificateX509Key;
import sun1.security.x509.KeyIdentifier;
import sun1.security.x509.PrivateKeyUsageExtension;
import sun1.security.x509.SubjectKeyIdentifierExtension;
import sun1.security.x509.X500Name;
import sun1.security.x509.X509CertImpl;
import sun1.security.x509.X509CertInfo;
import sun1.security.x509.X509Key;

final class CertAndKeyGen {
	private KeyPairGenerator keyGen;
	private PrivateKey privateKey;
	private SecureRandom prng;
	private PublicKey publicKey;
	private String sigAlg;

	static {
		Security.addProvider(new JavaProvider());
	}

	/**
	 * 构造方法
	 * @param algorithm 算法
	 * @param sigAlg 签名
	 * @throws NoSuchAlgorithmException 异常
	 */
	public CertAndKeyGen(String algorithm, String sigAlg) throws NoSuchAlgorithmException {
		this.keyGen = KeyPairGenerator.getInstance(algorithm);
		this.sigAlg = sigAlg;
	}

	/**
	 * 构造方法
	 * @param algorithm 算法
	 * @param sigAlg 签名
	 * @param provider provider
	 * @throws NoSuchAlgorithmException 异常
	 */
	public CertAndKeyGen(String algorithm, String sigAlg, String provider) throws NoSuchAlgorithmException {
		if (provider == null) {
			this.keyGen = KeyPairGenerator.getInstance(algorithm);
		} else {
			try {
				this.keyGen = KeyPairGenerator.getInstance(algorithm, provider);
			} catch (Exception e) {
				this.keyGen = KeyPairGenerator.getInstance(algorithm);
			}
		}
		this.sigAlg = sigAlg;
	}

	public void setRandom(SecureRandom random) {
		this.prng = random;
	}

	public void generate(int keySize) {
		try {
			if (this.prng == null) {
				this.prng = new SecureRandom();
			}
			keyGen.initialize(keySize, this.prng);
			KeyPair pair = keyGen.generateKeyPair();
			publicKey = pair.getPublic();
			privateKey = pair.getPrivate();
			if (!"X.509".equalsIgnoreCase(publicKey.getFormat())) {
				throw new IllegalArgumentException("公钥不是X.509, 是 " + publicKey.getFormat());
			}
		} catch (Exception e) {
			throw new IllegalArgumentException(e.getMessage());
		}
	}

	/**
	 * 获取公钥
	 * @return 返回X509密钥
	 */
	public X509Key getPublicKey() {
		if (publicKey instanceof X509Key) {
			return (X509Key) publicKey;
		}
		return null;
	}

	public PublicKey getPublicKeyAnyway() {
		return this.publicKey;
	}

	public PrivateKey getPrivateKey() {
		return this.privateKey;
	}

	/**
	 * 生成密钥
	 * @param param Builder.Param实体
	 * @throws Exception 异常
	 */
	public static void generate(KeyGenParams param) throws Exception {
		CertAndKeyGen gen = new CertAndKeyGen("RSA", "SHA256withRSA");
		gen.setRandom(SecureRandom.getInstance("SHA1PRNG"));
		gen.generate(2048);
		PrivateKey key = gen.getPrivateKey();
		CertificateExtensions extensions = new CertificateExtensions();
		extensions.set("SubjectKeyIdentifier", new SubjectKeyIdentifierExtension(new KeyIdentifier(gen.getPublicKeyAnyway()).getIdentifier()));
		X500Name name = new X500Name(param.commonName, param.organizationUnit, param.organizationName, param.localityName, param.stateName, param.country);
		Date date = new Date();
		long j = (param.days * 24) * 3600000;
		Date duration = new Date();
		duration.setTime(j + date.getTime());
		extensions.set("PrivateKeyUsage", new PrivateKeyUsageExtension(date, duration));
		X509Certificate selfCertificate = gen.getSelfCertificate(name, date, duration, extensions);
		File file = new File(param.storePath);
		if (!file.getParentFile().exists()) {
			file.getParentFile().mkdirs();
		}
		if (param.type == KeyType.X509) {
			FileOutputStream fos = new FileOutputStream(file);
			fos.write(key.getEncoded());
			fos.close();
			String encodeStr = new BASE64Encoder().encode(selfCertificate.getEncoded());
			FileOutputStream writeStream = new FileOutputStream(param.keyAlias);
			writeStream.write("-----BEGIN CERTIFICATE-----\n".getBytes());
			writeStream.write(encodeStr.getBytes());
			writeStream.write("\n-----END CERTIFICATE-----\n".getBytes());
			writeStream.close();
		} else {
			KeyStore store;
			if (param.type == KeyType.JKS) {
				store = KeyStore.getInstance("JKS");
			} else {
				store = KeyStore.getInstance("PKCS12");
			}
			if (file.exists()) {
				store.load(new FileInputStream(file), param.storePassword);
			} else {
				store.load(null);
			}
			store.setKeyEntry(param.keyAlias, key, param.keyPassword, new X509Certificate[]{selfCertificate});
			//System.out.println(store);
			store.store(new FileOutputStream(file), param.storePassword);
		}
	}

	public X509Certificate getSelfCertificate(X500Name name, Date date, long j) throws CertificateException, InvalidKeyException, SignatureException, NoSuchAlgorithmException, NoSuchProviderException {
		Date duration = new Date();
		duration.setTime(date.getTime() + (1000 * j));
		return getSelfCertificate(name, date, duration, null);
	}

	public X509Certificate getSelfCertificate(X500Name name, Date date, Date duration, CertificateExtensions extensions) throws CertificateException, InvalidKeyException, SignatureException, NoSuchAlgorithmException, NoSuchProviderException {
		try {
			CertificateValidity validity = new CertificateValidity(date, duration);
			X509CertInfo info = new X509CertInfo();
			info.set("version", new CertificateVersion(2));
			info.set("serialNumber", new CertificateSerialNumber(new Random().nextInt() & Integer.MAX_VALUE));
			info.set("algorithmID", new CertificateAlgorithmId(AlgorithmId.get(this.sigAlg)));
			info.set("subject", new CertificateSubjectName(name));
			info.set("key", new CertificateX509Key(this.publicKey));
			info.set("validity", validity);
			info.set("issuer", new CertificateIssuerName(name));
			if (extensions != null) {
				info.set("extensions", extensions);
			}
			X509CertImpl cert = new X509CertImpl(info);
			cert.sign(this.privateKey, this.sigAlg);
			return cert;
		} catch (IOException e) {
			throw new CertificateEncodingException("getSelfCert: " + e.getMessage());
		}
	}

	public X509Certificate getSelfCertificate(X500Name name, long j) throws CertificateException, InvalidKeyException, SignatureException, NoSuchAlgorithmException, NoSuchProviderException {
		return getSelfCertificate(name, new Date(), j);
	}
}
