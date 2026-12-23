package studio.androjs.lang.lint

import com.rapid.api.lang.engine.CancellationToken
import com.rapid.api.lang.engine.lint.Diagnostic
import com.rapid.api.lang.engine.lint.DiagnosticSeverity
import com.rapid.api.lang.engine.lint.LintProvider
import com.rapid.framework.data.document.Position
import com.rapid.framework.data.document.Range
import com.rapid.framework.vfs.VirtualFile
import org.mozilla.javascript.ast.ParseProblem
import studio.androjs.lang.base.JsLanguageContext
import studio.androjs.lang.base.JsLanguageProvider

class JsLintProvider(context: JsLanguageContext) : JsLanguageProvider(context), LintProvider {
    override fun lint(
        virtualFile: VirtualFile,
        token: CancellationToken
    ): List<Diagnostic>? {
        context.parse(virtualFile)
        return context.getErrors()?.run {
            map { problem ->
                Diagnostic().apply {
                    severity = if (problem.type == ParseProblem.Type.Warning)
                        DiagnosticSeverity.WARNING else DiagnosticSeverity.ERROR
                    message = problem.message
                    range = Range(
                        Position(problem.fileOffset),
                        Position(problem.fileOffset + problem.length)
                    )
                }
            }
        }
    }
}