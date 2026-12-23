package cn.tiecode.android.project.excepion

import android.util.ArrayMap
import cn.tiecode.api.android.provider.ExceptionTranslator
import cn.tiecode.api.android.provider.ExceptionTranslatorService
import com.rapid.framework.service.AbstractService

class ExceptionTranslatorServiceImpl : AbstractService(),
    ExceptionTranslatorService {

    private val translatorMap: MutableMap<String, ExceptionTranslator> = ArrayMap()

    init {
        registerTranslator(NullPointerException::class.java, NullPointerTranslator())
        registerTranslator(RuntimeException::class.java, RuntimeTranslator())
        registerTranslator(ClassCastException::class.java, ClassCastTranslator())
        registerTranslator(ArrayIndexOutOfBoundsException::class.java, ArrayIndexTranslator())
        registerTranslator(
            "android.view.ViewRootImpl\$CalledFromWrongThreadException",
            CalledFromWrongThreadTranslator()
        )
    }

    override fun registerTranslator(errClassName: String, translator: ExceptionTranslator) {
        translatorMap[errClassName] = translator
    }

    override fun registerTranslator(
        eClass: Class<out Throwable?>,
        translator: ExceptionTranslator
    ) {
        registerTranslator(eClass.name, translator)
    }

    override fun hasTranslator(errClassName: String): Boolean {
        return translatorMap.containsKey(errClassName)
    }

    override fun hasTranslator(eClass: Class<out Throwable?>): Boolean {
        return hasTranslator(eClass.name)
    }

    override fun getTranslator(errClassName: String): ExceptionTranslator? {
        return translatorMap[errClassName]
    }

    override fun getTranslator(eClass: Class<out Throwable?>): ExceptionTranslator? {
        return getTranslator(eClass.name)
    }
}