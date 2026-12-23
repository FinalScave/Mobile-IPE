package studio.java.base.lang.java.engine.formatting;

import org.openjdk.source.tree.BlockTree;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.ExpressionStatementTree;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.TreePathScanner;
import org.openjdk.source.util.Trees;

import studio.java.base.lang.java.compiler.CompileTask;

public class FindStatementAt extends TreePathScanner<TreePath, Long> {

    private SourcePositions pos;
    private CompilationUnitTree root;

    public FindStatementAt(CompileTask task) {
        this.pos = Trees.instance(task.task).getSourcePositions();
    }

    @Override
    public TreePath visitCompilationUnit(CompilationUnitTree t, Long find) {
        this.root = t;
        return reduce(super.visitCompilationUnit(t, find), getCurrentPath());
    }

    @Override
    public TreePath visitExpressionStatement(ExpressionStatementTree t, Long find) {
        long start = pos.getStartPosition(root, t);
        long end = pos.getEndPosition(root, t);
        if (start <= find && find <= end) {
            return getCurrentPath();
        }
        return super.visitExpressionStatement(t, find);
    }

    @Override
    public TreePath visitBlock(BlockTree t, Long find) {
        TreePath path = super.visitBlock(t, find);
        if (path != null) {
            return path;
        }
        long start = pos.getStartPosition(root, t);
        long end = pos.getEndPosition(root, t);
        if (start <= find && find <= end) {
            return getCurrentPath();
        }
        return path;
    }

    @Override
    public TreePath reduce(TreePath a, TreePath b) {
        if (a != null) return a;
        return b;
    }
}
