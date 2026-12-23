package cn.tiecode.android.event

import cn.tiecode.android.project.TiecodeAppProject
import cn.tiecode.android.util.StackTraceRetracer
import cn.tiecode.api.android.TiecodeAndroidApiKeys
import cn.tiecode.compiler.component.TCSourceMapping
import com.rapid.api.Platform
import com.rapid.api.ext.framework.BaseObject
import com.rapid.api.framework.common.receiver.LogReceiverEvent
import com.rapid.api.logging.Diagnostic
import com.rapid.api.logging.LogMessage
import com.rapid.api.logging.util.AndroidLogParser

class TieAppLogReceiverEvent : BaseObject(), LogReceiverEvent {

    private var isTieAppFilter = true

    private fun parseTrace(trace: StackTraceElement, mapping: TCSourceMapping): Diagnostic<*>? {
        return StackTraceRetracer.createFileDiagnostic(trace, mapping)
    }

    override fun onReceiveLogLine(logLine: String?) {
        try {
            val message: LogMessage = AndroidLogParser.parseLog(logLine)
            if (isTieAppFilter) {
                if ("TieApp" == message.getName()) {
                    platformLogger.log(message)
                }
            } else {
                platformLogger.log(message)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onReceiveStackTrace(throwable: Throwable) {
        throwable.printStackTrace()
        try {
            val logger = platformLogger
            val project: TiecodeAppProject = Platform.getProject() as TiecodeAppProject
            val mapping: TCSourceMapping = project.getSourceMapping() ?: return
            val service = getService(TiecodeAndroidApiKeys.PROVIDER_EXCEPTION_TRANSLATOR)
            var translator = service?.getTranslator(throwable.javaClass)
            val eName: String
            val eMsg: String?
            if (translator == null) {
                eName = throwable.javaClass.name
                eMsg = throwable.message
            } else {
                eName = translator.getTranslationName()
                eMsg = translator.getTranslationMessage(throwable.message, mapping)
            }
            logger.error("程序运行发生错误，具体信息如下: ")
            logger.error("错误类型: $eName")
            logger.error("错误信息: $eMsg")
            logger.error("错误堆栈: ")
            val traces = throwable.stackTrace
            for (trace in traces) {
                val diagnostic = parseTrace(trace, mapping)
                if (diagnostic != null) {
                    logger.diagnostic(diagnostic)
                }
            }
            throwable.cause?.also {
                translator = service?.getTranslator(it.javaClass)
                if (translator == null) {
                    logger.error("根源错误类型：" + it.javaClass.name)
                    logger.error("根源信息：" + it.message)
                } else {
                    translator.apply {
                        logger.error("根源错误类型：$translationName")
                        logger.error("根源信息：" + getTranslationMessage(it.message, mapping))
                    }
                }
                logger.error("根源堆栈: ")
                it.stackTrace.forEach { trace ->
                    val diagnostic = parseTrace(trace, mapping)
                    if (diagnostic != null) {
                        logger.diagnostic(diagnostic)
                    }
                }
            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
    }

    override fun onReceiveAppMemory(heapMemory: Long, freeMemory: Long, rssMemory: Long) {
        // do nothing
    }
}
