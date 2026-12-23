package studio.androjs.lang

import com.rapid.android.ui.widget.editor.sweetline.SweetLineLanguage
import com.rapid.api.lang.engine.highlight.token.IdentifierToken
import com.rapid.api.lang.engine.highlight.token.IdentifierTokenizer
import io.github.rosemoe.sora.lang.smartEnter.NewlineHandler
import io.github.rosemoe.sora.text.ContentReference
import java.io.IOException

class JsLanguage : SweetLineLanguage(ID, "javascript", false) {
    companion object {
        const val ID: String = "js"
    }

    override fun getIndentAdvance(content: ContentReference, line: Int, column: Int): Int {
        var width = 0
        val tokenizer = IdentifierTokenizer(content.getLine(line))
        var token: Int
        loop@ while (true) {
            try {
                token = tokenizer.yylex()
                if (token == IdentifierToken.EOF) break
                when (token) {
                    IdentifierToken.LBRACE -> {
                        width += 4
                        break@loop
                    }
                    IdentifierToken.RBRACE ->                         //width--;
                        break@loop
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
        return width
    }

    override fun useTab(): Boolean = false

    override fun getNewlineHandlers(): Array<NewlineHandler>? {
        return null
    }

    override fun getId(): String = ID
}
