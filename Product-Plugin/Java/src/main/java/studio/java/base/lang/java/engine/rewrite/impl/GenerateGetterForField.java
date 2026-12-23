package studio.java.base.lang.java.engine.rewrite.impl;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.tools.javac.tree.JCTree;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.hover.ShortTypePrinter;
import studio.java.base.lang.java.engine.rewrite.SingleRewrite;
import studio.java.base.lang.java.engine.rewrite.util.EditHelper;

/**
 * 为字段添加getter
 */
public class GenerateGetterForField implements SingleRewrite {
    final CompileTask task;
    final JCTree.JCVariableDecl tree;


    public GenerateGetterForField(CompileTask task, JCTree.JCVariableDecl tree) {
        this.task = task;
        this.tree = tree;
    }

    @Override
    public TextEdit rewrite(CompilerService compiler) {
        CompilationUnitTree root = task.root();
        int indent = EditHelper.indent(task.task, root, tree);
        Position position = EditHelper.insertAfter(task.task, root, tree);
        TextEdit edit = new TextEdit();
        String varType = ShortTypePrinter.NO_PACKAGE.print(tree.sym.asType());
        String text = EditHelper.printSpace(indent);
        text += "public " + varType + " get" + EditHelper.getHumpName(tree.name) + "() {\n";
        text += EditHelper.printSpace(indent + 4);
        text += "return this." + tree.name + ";\n";
        text += EditHelper.printSpace(indent);
        text += "}\n";
        edit.newText = text;
        edit.range = new Range(position, null);
        return edit;
    }
}
