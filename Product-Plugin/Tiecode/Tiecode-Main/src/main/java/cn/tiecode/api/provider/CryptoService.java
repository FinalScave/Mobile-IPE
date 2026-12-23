package cn.tiecode.api.provider;

import androidx.annotation.StringDef;

import com.rapid.framework.data.registry.ListRegistry;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.service.Service;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import cn.tiecode.foundation.extension.assembly.CryptoProviderAssembler;

/**
 * 加解密提供器
 *
 * @author ChaoYuan
 */
@AssembleBy(CryptoProviderAssembler.class)
public interface CryptoService extends Service, ListRegistry<CryptoService.CryptoHandler> {
    String MD5 = "MD5";
    String SHA1 = "SHA1";
    String SHA256 = "SHA256";
    String BASE64 = "BASE64";
    String URL = "URL";
    String UCS2 = "UCS2";
    String DES = "DES";
    String RC4 = "RC4";
    String AES = "AES";
    String RSA = "RSA";
    String HEX = "HEX";
    String BINARY = "BINARY";

    /**
     * 执行加密过程并返回加密结果,默认支持如下算法(其他算法由外部插件提供):
     * <ul>
     *     <li>{@link #MD5} - MD5摘要计算</li>
     *     <li>{@link #SHA1} - SHA1哈希摘要计算</li>
     *     <li>{@link #SHA256} - SHA256哈希摘要计算</li>
     *     <li>{@link #BASE64} - BASE64编码</li>
     *     <li>{@link #URL} - URL编码</li>
     *     <li>{@link #UCS2} - UCS2编码</li>
     *     <li>{@link #DES} - DES加密</li>
     *     <li>{@link #RC4} - RC4加密</li>
     *     <li>{@link #AES} - AES加密</li>
     *     <li>{@link #RSA} - RSA加密</li>
     *     <li>{@link #HEX} - 将源数据转换为十六进制数据</li>
     *     <li>{@link #BINARY} - 将源数据转换为二进制数据</li>
     * </ul>
     * @param algorithm 算法名称
     * @param source 欲加密的文本
     * @param key 密钥
     * @return 加密结果
     */
    String encrypt(@AlgorithmName String algorithm, String source, String key);

    /**
     * 执行解密过程并返回解密结果,默认支持如下算法(其他算法由外部插件提供):
     * <ul>
     *     <li>{@link #BASE64} - BASE64解码</li>
     *     <li>{@link #URL} - URL解码</li>
     *     <li>{@link #UCS2} - UCS2解码</li>
     *     <li>{@link #DES} - DES解密</li>
     *     <li>{@link #RC4} - RC4解密</li>
     *     <li>{@link #AES} - AES解密</li>
     *     <li>{@link #RSA} - RSA解密</li>
     *     <li>{@link #HEX} - 将十六进制数据转换为原数据</li>
     *     <li>{@link #BINARY} - 将二进制数据转换为原数据</li>
     * </ul>
     * @param algorithm 算法名称
     * @param source 欲解密的文本
     * @param key 密钥
     * @return 解密结果
     */
    String decrypt(@AlgorithmName String algorithm, String source, String key);

    /**
     * 取当前已经支持的所有算法名称
     */
    @AlgorithmName
    String[] getAlgorithmNames();

    /**
     * 获取指定的CryptoHandler
     * @param algorithmName 算法名称
     */
    CryptoHandler getCryptoHandler(@AlgorithmName String algorithmName);

    /**
     * CryptoHandler采用策略模式分发更恰当，既然该处封装为了Provider，就意味着外部是可以注册加密算法的
     * 如果使用switch-case分发，此provider则没有存在的意义，直接使用utils即可
     */
    interface CryptoHandler {
        @AlgorithmName
        String getName();

        //onXxx一般用于表示事件触发，加解密方法为过程方法，并非为事件，加on不太恰当，此处改为动词
        String encrypt(String source, String key);

        String decrypt(String source, String key);
    }

    @StringDef(value = {
            MD5, SHA1, SHA256, BASE64, URL, UCS2,
            DES, RC4, AES, RSA, HEX, BINARY
    }, open = true)
    @Retention(RetentionPolicy.CLASS)
    @Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
    @interface AlgorithmName {
    }
}
