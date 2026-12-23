package studio.java.base.lang.java.engine.rewrite.util;

import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.MethodInvocationTree;
import org.openjdk.source.util.*;

public class FindMethodCallAt extends TreeScanner<MethodInvocationTree, Integer> {
    private final SourcePositions pos;
    private CompilationUnitTree root;

    public FindMethodCallAt(JavacTask task) {
        pos = Trees.instance(task).getSourcePositions();
    }

    @Override
    public MethodInvocationTree visitCompilationUnit(CompilationUnitTree t, Integer find) {
        root = t;
        return super.visitCompilationUnit(t, find);
    }

    @Override
    public MethodInvocationTree visitMethodInvocation(MethodInvocationTree t, Integer find) {
        MethodInvocationTree smaller = super.visitMethodInvocation(t, find);
        if (smaller != null) {
            return smaller;
        }
        if (pos.getStartPosition(root, t) <= find && find < pos.getEndPosition(root, t)) {
            return t;
        }
        return null;
    }

    @Override
    public MethodInvocationTree reduce(MethodInvocationTree r1, MethodInvocationTree r2) {
        if (r1 != null) return r1;
        return r2;
    }
}
