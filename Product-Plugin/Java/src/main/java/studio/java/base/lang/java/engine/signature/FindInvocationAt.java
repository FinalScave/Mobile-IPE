package studio.java.base.lang.java.engine.signature;

import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.MethodInvocationTree;
import org.openjdk.source.tree.NewClassTree;
import org.openjdk.source.util.JavacTask;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.TreePathScanner;
import org.openjdk.source.util.Trees;

class FindInvocationAt extends TreePathScanner<TreePath, Long> {

    private final JavacTask task;
    private CompilationUnitTree root;

    FindInvocationAt(JavacTask task) {
        this.task = task;
    }

    @Override
    public TreePath visitCompilationUnit(CompilationUnitTree t, Long find) {
        root = t;
        return reduce(super.visitCompilationUnit(t, find), getCurrentPath());
    }

    @Override
    public TreePath visitMethodInvocation(MethodInvocationTree t, Long find) {
        SourcePositions pos = Trees.instance(task).getSourcePositions();
        long start = pos.getEndPosition(root, t.getMethodSelect()) + 1;
        long end = pos.getEndPosition(root, t) - 1;
        if (start <= find && find <= end) {
            return reduce(super.visitMethodInvocation(t, find), getCurrentPath());
        }
        return super.visitMethodInvocation(t, find);
    }

    @Override
    public TreePath visitNewClass(NewClassTree t, Long find) {
        SourcePositions pos = Trees.instance(task).getSourcePositions();
        long start = pos.getEndPosition(root, t.getIdentifier()) + 1;
        long end = pos.getEndPosition(root, t) - 1;
        if (start <= find && find <= end) {
            return reduce(super.visitNewClass(t, find), getCurrentPath());
        }
        return super.visitNewClass(t, find);
    }

    @Override
    public TreePath reduce(TreePath a, TreePath b) {
        if (a != null) return a;
        return b;
    }
}
