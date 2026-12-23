package studio.java.base.lang.java.engine.rewrite.util;

import com.rapid.util.function.Consumer;

import org.openjdk.source.tree.IdentifierTree;
import org.openjdk.source.tree.MemberReferenceTree;
import org.openjdk.source.tree.MemberSelectTree;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.TreePathScanner;

public class FindMethodReferences extends TreePathScanner<Void, Consumer<TreePath>> {

    @Override
    public Void visitMethod(MethodTree t, Consumer<TreePath> forEach) {
        forEach.accept(getCurrentPath());
        return super.visitMethod(t, forEach);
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

    @Override
    public Void visitMemberReference(MemberReferenceTree t, Consumer<TreePath> forEach) {
        forEach.accept(getCurrentPath());
        return super.visitMemberReference(t, forEach);
    }
}
