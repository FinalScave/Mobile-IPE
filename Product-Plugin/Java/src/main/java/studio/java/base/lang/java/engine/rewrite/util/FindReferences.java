package studio.java.base.lang.java.engine.rewrite.util;

import com.rapid.util.function.Consumer;

import org.openjdk.source.tree.IdentifierTree;
import org.openjdk.source.tree.MemberReferenceTree;
import org.openjdk.source.tree.MemberSelectTree;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.TreePathScanner;

public class FindReferences extends TreePathScanner<Void, Consumer<TreePath>> {
    @Override
    public Void visitVariable(VariableTree node, Consumer<TreePath> forEach) {
        forEach.accept(getCurrentPath());
        return super.visitVariable(node, forEach);
    }

    @Override
    public Void visitIdentifier(IdentifierTree node, Consumer<TreePath> forEach) {
        forEach.accept(getCurrentPath());
        return super.visitIdentifier(node, forEach);
    }

    @Override
    public Void visitMemberSelect(MemberSelectTree node, Consumer<TreePath> forEach) {
        forEach.accept(getCurrentPath());
        return super.visitMemberSelect(node, forEach);
    }

    @Override
    public Void visitMemberReference(MemberReferenceTree node, Consumer<TreePath> forEach) {
        forEach.accept(getCurrentPath());
        return super.visitMemberReference(node, forEach);
    }
}
