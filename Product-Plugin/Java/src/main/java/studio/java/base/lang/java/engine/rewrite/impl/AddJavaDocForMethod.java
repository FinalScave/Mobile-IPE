package studio.java.base.lang.java.engine.rewrite.impl;

import com.rapid.api.lang.engine.action.CodeAction;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

import org.openjdk.javax.lang.model.type.TypeKind;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.tools.javac.tree.JCTree;
import org.openjdk.tools.javac.util.Name;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.SingleRewrite;
import studio.java.base.lang.java.engine.rewrite.util.EditHelper;

/**
 * 为method添加JavaDoc
 */
public class AddJavaDocForMethod implements SingleRewrite {
    final CompileTask task;
    final JCTree.JCMethodDecl tree;


    public AddJavaDocForMethod(CompileTask task, JCTree.JCMethodDecl tree) {
        this.task = task;
        this.tree = tree;
    }

    @Override
    public TextEdit rewrite(CompilerService compiler) {
        CompilationUnitTree root = task.root();
        int indent = EditHelper.indent(task.task, root, tree);
        Position position = EditHelper.insertBefore(task.task, root, tree);
        CodeAction action = new CodeAction();
        Name methodName = tree.getName();
        action.title = "Add javadoc for '" + methodName + "'";
        TextEdit edit = new TextEdit();
        String text = EditHelper.printSpace(indent) + "/**\n";
        text += EditHelper.printSpace(indent + 1) + "* " + methodName + "\n";
        if (tree.params != null) {
            for (JCTree.JCVariableDecl param : tree.params) {
                text += EditHelper.printSpace(indent + 1) + "* @param " + param.name + " \n";
            }
        }
        if (tree.sym.getReturnType().getKind() != TypeKind.VOID) {
            text += EditHelper.printSpace(indent + 1) + "* @return \n";
        }
        text += EditHelper.printSpace(indent + 1) + "*/\n";
        edit.newText = text;
        edit.range = new Range(position, null);
        return edit;
    }
}
