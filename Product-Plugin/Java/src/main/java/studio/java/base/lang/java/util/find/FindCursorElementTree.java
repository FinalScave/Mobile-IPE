package studio.java.base.lang.java.util.find;

import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.IdentifierTree;
import org.openjdk.source.tree.LiteralTree;
import org.openjdk.source.tree.MemberReferenceTree;
import org.openjdk.source.tree.MemberSelectTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.JavacTask;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePathScanner;
import org.openjdk.source.util.Trees;

public class FindCursorElementTree extends TreePathScanner<Tree, Long> {

    private final JavacTask task;
    private CompilationUnitTree root;

    public FindCursorElementTree(JavacTask task) {
        this.task = task;
    }

    @Override
    public Tree visitCompilationUnit(CompilationUnitTree t, Long find) {
        root = t;
        return super.visitCompilationUnit(t, find);
    }

    @Override
    public Tree visitLiteral(LiteralTree t, Long find) {
        SourcePositions pos = Trees.instance(task).getSourcePositions();
        long start = pos.getStartPosition(root, t);
        long end = pos.getEndPosition(root, t);
        if (start <= find && find < end) {
            return getCurrentPath().getLeaf();
        }
        return super.visitLiteral(t, find);
    }

    @Override
    public Tree visitIdentifier(IdentifierTree t, Long find) {
        SourcePositions pos = Trees.instance(task).getSourcePositions();
        long start = pos.getStartPosition(root, t);
        long end = pos.getEndPosition(root, t);
        if (start <= find && find < end) {
            return getCurrentPath().getLeaf();
        }
        return super.visitIdentifier(t, find);
    }

    @Override
    public Tree visitMemberSelect(MemberSelectTree t, Long find) {
        SourcePositions pos = Trees.instance(task).getSourcePositions();
        long start = pos.getEndPosition(root, t.getExpression()) + 1;
        long end = pos.getEndPosition(root, t);
        if (start <= find && find < end) {
            return getCurrentPath().getLeaf();
        }
        return super.visitMemberSelect(t, find);
    }

    @Override
    public Tree visitMemberReference(MemberReferenceTree t, Long find) {
        SourcePositions pos = Trees.instance(task).getSourcePositions();
        long start = pos.getStartPosition(root, t.getQualifierExpression()) + 2;
        long end = pos.getEndPosition(root, t);
        if (start <= find && find < end) {
            return getCurrentPath().getLeaf();
        }
        return super.visitMemberReference(t, find);
    }

    @Override
    public Tree reduce(Tree a, Tree b) {
        if (a != null) return a;
        else return b;
    }
}
