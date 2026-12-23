package studio.java.base.lang.java.engine.rewrite.util;

import com.rapid.util.function.Consumer;

import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.IdentifierTree;
import org.openjdk.source.tree.MemberSelectTree;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.TreePathScanner;

public class FindFieldReferences extends TreePathScanner<Void, Consumer<TreePath>> {

    @Override
    public Void visitVariable(VariableTree t, Consumer<TreePath> forEach) {
        TreePath path = getCurrentPath();
        if (path.getParentPath().getLeaf() instanceof ClassTree) {
            forEach.accept(path);
        }
        return super.visitVariable(t, forEach);
    }

    @Override
    public Void visitIdentifier(IdentifierTree t, Consumer<TreePath> forEach) {
        forEach.accept(getCurrentPath());
        return super.visitIdentifier(t, forEach);
    }

    @Override
    public Void visitMemberSelect(MemberSelectTree t, Consumer<TreePath> forEach) {
        forEach.accept(getCurrentPath());
        return super.visitMemberSelect(t, forEach);
    }
}
