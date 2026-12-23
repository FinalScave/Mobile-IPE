package studio.java.base.lang.java.engine.completion;

import org.openjdk.source.tree.CaseTree;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.ErroneousTree;
import org.openjdk.source.tree.IdentifierTree;
import org.openjdk.source.tree.ImportTree;
import org.openjdk.source.tree.MemberReferenceTree;
import org.openjdk.source.tree.MemberSelectTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.JavacTask;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.TreePathScanner;
import org.openjdk.source.util.Trees;

class FindCompletionsAt extends TreePathScanner<TreePath, Long> {

    private final JavacTask task;
    private CompilationUnitTree root;
    private SourcePositions pos;

    FindCompletionsAt(JavacTask task) {
        this.task = task;
        this.pos = Trees.instance(task).getSourcePositions();
    }

    @Override
    public TreePath visitCompilationUnit(CompilationUnitTree t, Long find) {
        root = t;
        return reduce(super.visitCompilationUnit(t, find), getCurrentPath());
    }

    @Override
    public TreePath visitIdentifier(IdentifierTree t, Long find) {
        long start = pos.getStartPosition(root, t);
        long end = pos.getEndPosition(root, t);
        if (start <= find && find <= end) {
            return getCurrentPath();
        }
        return super.visitIdentifier(t, find);
    }

    @Override
    public TreePath visitMemberSelect(MemberSelectTree t, Long find) {
        long start = pos.getEndPosition(root, t.getExpression()) + 1;
        long end = pos.getEndPosition(root, t);
        if (start <= find && find <= end) {
            return getCurrentPath();
        }
        return super.visitMemberSelect(t, find);
    }

    @Override
    public TreePath visitMemberReference(MemberReferenceTree t, Long find) {
        long start = pos.getEndPosition(root, t.getQualifierExpression()) + 2;
        long end = pos.getEndPosition(root, t);
        if (start <= find && find <= end) {
            return getCurrentPath();
        }
        return super.visitMemberReference(t, find);
    }

    @Override
    public TreePath visitCase(CaseTree t, Long find) {
        long start = pos.getStartPosition(root, t) + "case".length();
        long end = pos.getEndPosition(root, t.getExpression());
        if (start <= find && find <= end) {
            return getCurrentPath().getParentPath();
        }
        return super.visitCase(t, find);
    }

    @Override
    public TreePath visitImport(ImportTree t, Long find) {
        long start = pos.getStartPosition(root, t.getQualifiedIdentifier());
        long end = pos.getEndPosition(root, t.getQualifiedIdentifier());
        if (start <= find && find <= end) {
            return getCurrentPath();
        }
        return super.visitImport(t, find);
    }

    @Override
    public TreePath visitVariable(VariableTree t, Long find) {
        TreePath smaller = super.visitVariable(t, find);
        if (smaller != null) {
            return smaller;
        }
        long start = pos.getEndPosition(root, t.getType());
        long end = pos.getEndPosition(root, t);
        if (start <= find && find <= end) {
            return getCurrentPath();
        }
        return null;
    }

    @Override
    public TreePath visitErroneous(ErroneousTree t, Long find) {
        if (t.getErrorTrees() == null) return null;
        for (Tree e : t.getErrorTrees()) {
            TreePath found = scan(e, find);
            if (found != null) return found;
        }
        return null;
    }

    @Override
    public TreePath reduce(TreePath a, TreePath b) {
        if (a != null) return a;
        return b;
    }
}
