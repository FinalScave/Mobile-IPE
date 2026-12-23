package studio.androjs.lang.completion

import androidx.collection.ArrayMap
import org.mozilla.javascript.Token
import org.mozilla.javascript.ast.AstNode
import org.mozilla.javascript.ast.AstRoot
import org.mozilla.javascript.ast.FunctionNode
import org.mozilla.javascript.ast.NodeVisitor

class FindCompletionAtVisitor : NodeVisitor {
    private var smallestNode: AstNode? = null
    private var smallestLength = Int.MAX_VALUE
    private var targetPosition = 0
    private val functions = ArrayMap<String, FunctionNode>()

    fun findAt(root: AstRoot, position: Int): AstNode? {
        this.targetPosition = position
        root.visit(this)
        return smallestNode
    }

    fun getFunction(name: String): FunctionNode? = functions[name]

    override fun visit(node: AstNode): Boolean {
        val length = node.length
        val absolutePosition = node.absolutePosition
        if (absolutePosition <= targetPosition && absolutePosition + length >= targetPosition) {
            if (length < smallestLength) {
                smallestLength = length
                smallestNode = node
            }
        }
        if (node.type == Token.FUNCTION) {
            val func = node as FunctionNode
            functions[func.name] = func
        }
        return true
    }
}