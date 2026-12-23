package studio.androjs.lang.completion

import com.rapid.api.lang.engine.CancellationToken
import com.rapid.api.lang.engine.completion.CompletionItem
import com.rapid.api.lang.engine.completion.CompletionItemKind
import com.rapid.api.lang.engine.completion.CompletionParams
import com.rapid.api.lang.engine.completion.CompletionProvider
import com.rapid.api.lang.engine.completion.CompletionResult
import com.rapid.framework.vfs.VirtualFile
import org.mozilla.javascript.NativeJavaClass
import org.mozilla.javascript.NativeJavaObject
import org.mozilla.javascript.Token
import org.mozilla.javascript.ast.AstNode
import org.mozilla.javascript.ast.ExpressionStatement
import org.mozilla.javascript.ast.FunctionCall
import org.mozilla.javascript.ast.FunctionNode
import org.mozilla.javascript.ast.Name
import org.mozilla.javascript.ast.PropertyGet
import studio.androjs.lang.base.JsLanguageContext
import studio.androjs.lang.base.JsLanguageProvider
import java.lang.reflect.Method
import java.lang.reflect.Modifier

class JsCompletionProvider(context: JsLanguageContext) : JsLanguageProvider(context),
    CompletionProvider {
    companion object {
        @JvmStatic
        val KEYWORDS = arrayOf(
            "function", "class", "const", "constructor", "delete", "extends", "get", "set",
            "var", "let", "static", "super", "this", "typeof", "instanceof", "yield", "new",
            "await", "async",
            "break", "case", "switch", "continue", "default", "finally", "try", "catch",
            "for", "if", "do", "while", "else", "return", "throw", "with",
            "import", "export", "from", "as", "in", "new", "null", "true", "false", "void", "undefined",
            // RhinoJS特殊函数和内置变量
            "importClass", "importPackage", "activity"
        )

        @JvmStatic
        val INTERNAL_TYPES = arrayOf(
            "Platform", "Unit", "Key", "DataKeys", "ServiceKeys", "EventKeys"
        )

        @JvmStatic
        val INTERNAL_FUNCTIONS = arrayOf(
            "withData(key, callback)", "withService(key, callback)", "getData(key)",
            "getService(key)", "getActivity()", "getContext()"
        )
    }

    private var token: CancellationToken? = null

    override fun complete(
        params: CompletionParams,
        result: CompletionResult,
        token: CancellationToken
    ) {
        this.token = token
        val astRoot = context.parse(params.virtualFile)
        val visitor = FindCompletionAtVisitor()
        val astNode = visitor.findAt(astRoot, params.position.index) ?: return

        try {
            context.scriptRunner.runScript(astRoot)
        } catch (_: Exception) { }

        if (astNode.type == Token.EXPR_RESULT) {
            val expr = (astNode as ExpressionStatement).expression
            when (expr.type) {
                Token.NAME -> completeIdentifier(
                    params.virtualFile,
                    (expr as Name).identifier,
                    visitor,
                    expr,
                    result
                )
            }
        } else if (astNode.type == Token.NAME) {
            val parent = astNode.parent
            when (parent.type) {
                Token.GETPROP -> completePropertyAccess(
                    params.virtualFile,
                    params.partial,
                    parent,
                    result
                )
                Token.CALL -> completeIdentifier(
                    params.virtualFile,
                    params.partial,
                    visitor,
                    parent,
                    result
                )
            }
        } else if (astNode.type == Token.GETPROP && params.triggerChar == '.') {
            completePropertyAccess(
                params.virtualFile,
                params.partial,
                astNode,
                result
            )
        }
    }

    override fun resolve(item: CompletionItem?) {
    }

    private fun completeIdentifier(
        file: VirtualFile,
        partial: String,
        visitor: FindCompletionAtVisitor,
        astNode: AstNode,
        result: CompletionResult) {
        if (token?.isCancellationRequested == true || partial.isEmpty()) {
            return
        }
        context.getAst(file)?.apply {
            symbols?.onEach {
                if (it.name.startsWith(partial, true)) {
                    if (it.declType == Token.FUNCTION) {
                        val funcName = it.name
                        val function = visitor.getFunction(funcName)
                        if (function == null) {
                            result.add(method(funcName, funcName))
                        } else {
                            result.add(method(funcName, genJSFunctionSignature(function), funcName, astNode !is FunctionCall))
                        }
                    } else if (it.declType == Token.VAR) {
                        val varName = it.name
                        val value = context.runtime.getVariable(varName)
                        if (value == null) {
                            result.add(variable(varName, varName))
                        } else {
                            result.add(variable(varName, value.javaClass.name, varName))
                        }
                    }
                }
            }
        }
        addInternalNames(KEYWORDS, CompletionItemKind.Keyword, "Keyword", partial, result)
        addInternalNames(INTERNAL_TYPES, CompletionItemKind.Class, "Type", partial, result)
        addInternalNames(INTERNAL_FUNCTIONS, CompletionItemKind.Function, "Function", partial, result)
    }

    private fun completePropertyAccess(file: VirtualFile, partial: String, astNode: AstNode, result: CompletionResult) {
        if (token?.isCancellationRequested == true) {
            return
        }
        val propertyGet = astNode as PropertyGet
        val jsObj = context.runtime.runScript(propertyGet.left.toSource())
        val javaClass: Class<*>? = when (jsObj) {
            is NativeJavaClass -> {
                jsObj.unwrap() as Class<*>
            }
            is NativeJavaObject -> {
                jsObj.unwrap().javaClass
            }
            else -> null
        }
        javaClass?.also {clazz ->
            clazz.methods.onEach {
                val methodName = it.name
                if ((it.modifiers and Modifier.PUBLIC) != 0 && methodName.startsWith(partial, true)) {
                    result.add(method(methodName, genMethodSignature(it), methodName, propertyGet.parent !is FunctionCall))
                }
            }
            clazz.fields.onEach {
                val fieldName = it.name
                if ((it.modifiers and Modifier.PUBLIC) != 0 && fieldName.startsWith(partial, true)) {
                    result.add(variable(fieldName, it.type.name, fieldName))
                }
            }
        }
    }

    private fun addInternalNames(
        source: Array<String>,
        kind: Int,
        desc: String,
        partial: String,
        result: CompletionResult
    ) {
        source.forEach {
            if (it.startsWith(partial, true)) {
                result.add(CompletionItem().apply {
                    this.kind = kind
                    label = it
                    detail = desc
                    insertText = it.substringBefore('(')
                })
            }
        }
    }

    private fun method(name: String, content: String, addParen: Boolean = false): CompletionItem {
        return CompletionItem().apply {
            kind = CompletionItemKind.Function
            label = name
            detail = "Function"
            insertText = content + if (addParen) "(" else ""
        }
    }

    private fun method(name: String, desc: String, content: String, addParen: Boolean = false): CompletionItem {
        return CompletionItem().apply {
            kind = CompletionItemKind.Function
            label = name
            detail = desc
            insertText = content + if (addParen) "(" else ""
        }
    }

    private fun variable(name: String, content: String): CompletionItem {
        return CompletionItem().apply {
            kind = CompletionItemKind.Field
            label = name
            detail = "Variable"
            insertText = content
        }
    }

    private fun variable(name: String, desc: String, content: String): CompletionItem {
        return CompletionItem().apply {
            kind = CompletionItemKind.Field
            label = name
            detail = desc
            insertText = content
        }
    }

    private fun genMethodSignature(method: Method): String {
        var text = method.name + "("
        method.parameterTypes.onEachIndexed { index, klass ->
            if (index > 0) {
                text += ","
            }
            text += klass.simpleName
        }
        return "$text)"
    }

    private fun genJSFunctionSignature(function: FunctionNode): String {
        var text = function.name + "("
        function.params.onEachIndexed { index, node ->
            if (index > 0) {
                text += ","
            }
            text += node.toSource()
        }
        return "$text)"
    }
}