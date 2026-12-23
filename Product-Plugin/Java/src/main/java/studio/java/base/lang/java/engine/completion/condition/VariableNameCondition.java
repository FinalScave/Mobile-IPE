package studio.java.base.lang.java.engine.completion.condition;

import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.TreePath;
import org.openjdk.tools.javac.tree.JCTree;

import studio.java.base.lang.java.compiler.CompileTask;

public class VariableNameCondition implements TreePathCondition {
    @Override
    public boolean test(TreePath target, CompileTask task) {
        Tree leaf = target.getLeaf();
        if (leaf.getKind() == Tree.Kind.VARIABLE) {
            JCTree.JCVariableDecl variableDecl = (JCTree.JCVariableDecl) leaf;
            if (variableDecl.name.contentEquals("<error>")) {
                return true;
            }
        }
        return false;
    }
}
