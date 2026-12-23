package studio.androjs.lang

import com.rapid.api.lang.engine.DefaultLanguageEngine
import com.rapid.api.lang.engine.LanguageContext
import studio.androjs.lang.base.JsLanguageContext
import studio.androjs.lang.completion.JsCompletionProvider
import studio.androjs.lang.lint.JsLintProvider

class JsLanguageEngine : DefaultLanguageEngine() {
    private val context = JsLanguageContext()

    init {
        completion = JsCompletionProvider(context)
        lint = JsLintProvider(context)
    }

    override fun getContext(): LanguageContext = context
}