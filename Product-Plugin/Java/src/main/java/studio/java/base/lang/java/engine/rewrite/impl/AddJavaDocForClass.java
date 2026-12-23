package studio.java.base.lang.java.engine.rewrite.impl;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.tools.javac.tree.JCTree;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.SingleRewrite;
import studio.java.base.lang.java.engine.rewrite.util.EditHelper;

/**
 * 为class添加JavaDoc
 */
public class AddJavaDocForClass implements SingleRewrite {
    final CompileTask task;
    final JCTree.JCClassDecl tree;


    public AddJavaDocForClass(CompileTask task, JCTree.JCClassDecl tree) {
        this.task = task;
        this.tree = tree;
    }

    @Override
    public TextEdit rewrite(CompilerService compiler) {
        CompilationUnitTree root = task.root();
        int indent = EditHelper.indent(task.task, root, tree);
        Position position = EditHelper.insertBefore(task.task, root, tree);
        TextEdit edit = new TextEdit();
        String text = EditHelper.printSpace(indent) + "/**\n";
        text += EditHelper.printSpace(indent + 1);
        text += "* " + tree.getSimpleName() + "\n";
        text += EditHelper.printSpace(indent + 1);
        text += "*/\n";
        edit.newText = text;
        edit.range = new Range(position, null);
        return edit;
    }
}
