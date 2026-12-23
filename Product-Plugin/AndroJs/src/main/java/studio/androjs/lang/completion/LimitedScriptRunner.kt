package studio.androjs.lang.completion

import com.rapid.api.Platform
import com.rapid.framework.program.js.JSRuntime
import org.mozilla.javascript.Token
import org.mozilla.javascript.ast.AstNode
import org.mozilla.javascript.ast.AstRoot
import org.mozilla.javascript.ast.ExpressionStatement
import org.mozilla.javascript.ast.FunctionCall
import org.mozilla.javascript.ast.Name
import org.mozilla.javascript.ast.NodeVisitor
import studio.androjs.page.StubPage

/**
 * 仅执行import语句、变量定义、赋值的JS脚本执行器
 */
class LimitedScriptRunner(private val runtime: JSRuntime) : NodeVisitor {
    /**
     * 允许执行的函数
     */
    private val allowedFunctions = arrayOf(
        "importClass", "importPackage", "load"
    )

    fun runScript(astRoot: AstRoot) {
        runtime.reset()
        runtime.loadBuiltinEnv()
        runtime.setJavaObject("localPath", Platform.getProject().projectDir.path)
        runtime.setJavaObject("activity", StubPage().apply {
            attachActivity(Platform.getActivity())
        })
        astRoot.visit(this)
    }

    fun releaseEnv() {
        runtime.setJavaObject("activity", null)
    }

    override fun visit(node: AstNode): Boolean {
        if (node.type == Token.EXPR_RESULT) {
            val expr = (node as ExpressionStatement).expression
            when (expr.type) {
                Token.CALL -> {
                    val call = expr as FunctionCall
                    if (call.target.type != Token.NAME) {
                        return true
                    }
                    val name = call.target as Name
                    if (!allowedFunctions.contains(name.identifier)) {
                        return true
                    }
                    runtime.runScript(expr.toSource())
                }
                Token.ASSIGN -> {
                    if (!expr.toSource().contains("activity.")) {
                        runtime.runScript(expr.toSource())
                    }
                }
            }
        } else if (node.type == Token.VAR) {
            runtime.runScript(node.toSource())
        }
        return true
    }
}