package studio.androjs.lang.base

import com.rapid.api.lang.engine.DefaultLanguageContext
import com.rapid.api.project.Project
import com.rapid.framework.program.js.JSRuntime
import com.rapid.framework.vfs.VirtualFile
import com.rapid.program.impl.js.rhino.RhinoJSRuntime
import org.mozilla.javascript.CompilerEnvirons
import org.mozilla.javascript.Parser
import org.mozilla.javascript.ast.AstRoot
import org.mozilla.javascript.ast.ErrorCollector
import org.mozilla.javascript.ast.ParseProblem
import studio.androjs.lang.completion.LimitedScriptRunner
import java.util.concurrent.ConcurrentHashMap


class JsLanguageContext : DefaultLanguageContext() {
    private val compilerEnv = CompilerEnvirons.ideEnvirons().apply {
        isStrictMode = false
    }
    private val symbolMap = ConcurrentHashMap<VirtualFile, AstRoot>()
    val runtime: JSRuntime = RhinoJSRuntime()
    val scriptRunner = LimitedScriptRunner(runtime)

    override fun didCloseProject(project: Project?) {
        scriptRunner.releaseEnv()
    }

    fun parse(file: VirtualFile): AstRoot {
        (compilerEnv.errorReporter as ErrorCollector).errors.clear()
        val astRoot = Parser(compilerEnv).let {
            val code = getDynamicContent(file)
            it.parse(code, file.path, 0)
        }
        symbolMap[file] = astRoot
        return astRoot
    }

    fun getAst(file: VirtualFile) = symbolMap[file]

    fun getErrors(): MutableList<ParseProblem>? {
        return (compilerEnv.errorReporter as ErrorCollector).errors
    }
}