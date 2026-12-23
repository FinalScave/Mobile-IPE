package cn.tiecode.foundation.framework;

import com.rapid.util.text.StringUtils;
import com.rapid.util.crypto.CryptoUtils;
import com.rapid.framework.data.registry.DefaultListRegistry;
import com.rapid.util.collection.CollectionUtils;
import com.rapid.util.function.Function2;

import cn.tiecode.api.provider.CryptoService;

public class CryptoServiceImpl extends DefaultListRegistry<CryptoService.CryptoHandler>
        implements CryptoService {

    public CryptoServiceImpl() {
        addDefaultCryptoHandlers();
    }

    @Override
    public String encrypt(@AlgorithmName String algorithm, String source, String key) {
        CryptoHandler cryptoHandler = getCryptoHandler(algorithm);
        if (cryptoHandler == null) {
            return null;
        }
        return cryptoHandler.encrypt(source, key);
    }

    @Override
    public String decrypt(@AlgorithmName String algorithm, String source, String key) {
        CryptoHandler cryptoHandler = getCryptoHandler(algorithm);
        if (cryptoHandler == null) {
            return null;
        }
        return cryptoHandler.decrypt(source, key);
    }

    @AlgorithmName
    @Override
    public String[] getAlgorithmNames() {
        String[] names = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            names[i] = list.get(i).getName();
        }
        return names;
    }

    @Override
    public CryptoHandler getCryptoHandler(@AlgorithmName String algorithmName) {
        return CollectionUtils.findFirst(list, item -> StringUtils.isEqualIgnoreCase(item.getName(), algorithmName));
    }

    private void addDefaultCryptoHandlers() {
        addCryptoHandler(MD5,
                (source, key) -> CryptoUtils.md5(source),
                new ThrowExceptionFunction2("Can not decrypt MD5 value")
        );
        addCryptoHandler(SHA1,
                (source, key) -> CryptoUtils.sha1(source),
                new ThrowExceptionFunction2("Can not decrypt SHA1 value")
        );
        addCryptoHandler(SHA256,
                (source, key) -> CryptoUtils.sha256(source),
                new ThrowExceptionFunction2("Can not decrypt SHA256 value")
        );
        addCryptoHandler(BASE64,
                (source, key) -> CryptoUtils.base64EncodeToString(source),
                (source, key) -> CryptoUtils.base64DecodeToString(source)
        );
        addCryptoHandler(URL,
                (source, key) -> CryptoUtils.urlEncode(source),
                (source, key) -> CryptoUtils.urlDecode(source)
        );
        addCryptoHandler(UCS2,
                (source, key) -> CryptoUtils.ucs2Encode(source),
                (source, key) -> CryptoUtils.ucs2Decode(source)
        );
        addCryptoHandler(HEX,
                (source, key) -> CryptoUtils.hexEncode(source),
                (source, key) -> CryptoUtils.hexDecode(source)
        );
        addCryptoHandler(BINARY,
                (source, key) -> CryptoUtils.binaryEncode(source),
                (source, key) -> CryptoUtils.binaryDecode(source)
        );
        addCryptoHandler(DES, CryptoUtils::desEncrypt, CryptoUtils::desDecrypt);
        addCryptoHandler(RC4, CryptoUtils::rc4Encrypt, CryptoUtils::rc4Decrypt);
        addCryptoHandler(AES, CryptoUtils::aesEncrypt, CryptoUtils::aesDecrypt);
        addCryptoHandler(RSA, CryptoUtils::rsaEncrypt, CryptoUtils::rsaDecrypt);
    }

    private void addCryptoHandler(@AlgorithmName String name,
                                  Function2<String, String, String> encryption,
                                  Function2<String, String, String> decryption) {
        add(new InternalCryptoHandler(name, encryption, decryption));
    }

    private final static class InternalCryptoHandler implements CryptoHandler {
        private final String name;
        private final Function2<String, String, String> encryption;
        private final Function2<String, String, String> decryption;

        public InternalCryptoHandler(
                String name,
                Function2<String, String, String> encryption,
                Function2<String, String, String> decryption
        ) {
            this.name = name;
            this.encryption = encryption;
            this.decryption = decryption;
        }

        @AlgorithmName
        @Override
        public String getName() {
            return name;
        }

        @Override
        public String encrypt(String source, String key) {
            return encryption.apply(source, key);
        }

        @Override
        public String decrypt(String source, String key) {
            return decryption.apply(source, key);
        }
    }

    private final static class ThrowExceptionFunction2 implements Function2<String, String, String> {
        private final String message;

        public ThrowExceptionFunction2(String message) {
            this.message = message;
        }

        @Override
        public String apply(String arg1, String arg2) {
            throw new ArithmeticException(message);
        }
    }
}