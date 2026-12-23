package studio.java.base.lang.java.engine.completion.condition;

import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.TreePath;
import org.openjdk.tools.javac.tree.JCTree;

import studio.java.base.lang.java.compiler.CompileTask;

public class NewAnonymousClassCondition implements TreePathCondition {
    @Override
    public boolean test(TreePath target, CompileTask task) {
        Tree leaf = target.getParentPath().getLeaf();
        Tree.Kind kind = leaf.getKind();
        if (kind == Tree.Kind.NEW_CLASS) {
            JCTree.JCNewClass newClass = (JCTree.JCNewClass) leaf;
            if (newClass.args == null) {
                return true;
            }
        }
        return false;
    }
}
