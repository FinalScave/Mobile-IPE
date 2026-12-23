package cn.tiecode.api.android.provider;

import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.service.Service;

/**
 * 运行异常翻译功能提供器
 * @author Scave
 */
@AssembleBy(ExceptionTranslatorProviderAssembler.class)
public interface ExceptionTranslatorService extends Service {

    /**
     * 注册异常处理器
     * @param errClassName 异常类名称
     * @param translator 异常处理器
     */
    void registerTranslator(String errClassName, ExceptionTranslator translator);

    /**
     * 注册异常处理器
     * @param eClass 异常类
     * @param translator 异常处理器
     */
    void registerTranslator(Class<? extends Throwable> eClass, ExceptionTranslator translator);

    /**
     * 判断是否存在指定异常类的处理器
     * @param errClassName 异常类名称
     */
    boolean hasTranslator(String errClassName);

    /**
     * 判断是否存在指定异常类的处理器
     * @param eClass 异常类
     */
    boolean hasTranslator(Class<? extends Throwable> eClass);

    /**
     * 获取异常处理器
     * @param errClassName 异常类名称
     */
    ExceptionTranslator getTranslator(String errClassName);

    /**
     * 获取异常处理器
     * @param eClass 异常类
     */
    ExceptionTranslator getTranslator(Class<? extends Throwable> eClass);
}
