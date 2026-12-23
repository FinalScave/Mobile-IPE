package studio.androjs.lang

import com.rapid.api.lang.Language
import com.rapid.api.lang.factory.LanguageFactory

class JsLanguageFactory : LanguageFactory {
    override fun getLanguageId(): String = JsLanguage.ID

    override fun getAssociateFileType(): String = "js"

    override fun newLanguage(): Language = JsLanguage()
}
