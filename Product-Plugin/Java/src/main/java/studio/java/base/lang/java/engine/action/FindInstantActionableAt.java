package studio.java.base.lang.java.engine.action;

import com.rapid.framework.data.document.Position;

import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.JavacTask;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePathScanner;
import org.openjdk.source.util.Trees;

public class FindInstantActionableAt extends TreePathScanner<Tree, Position> {

    private final JavacTask task;
    private SourcePositions pos;
    private CompilationUnitTree root;
    private LineMap lineMap;

    public FindInstantActionableAt(JavacTask task) {
        this.task = task;
        this.pos = Trees.instance(task).getSourcePositions();
    }

    @Override
    public Tree visitCompilationUnit(CompilationUnitTree t, Position find) {
        root = t;
        lineMap = root.getLineMap();
        return super.visitCompilationUnit(t, find);
    }

    @Override
    public Tree visitClass(ClassTree t, Position find) {
        long start = pos.getStartPosition(root, t);
        int line = (int) lineMap.getLineNumber(start);
        if (find.line == line - 1) {
            return getCurrentPath().getLeaf();
        }
        return super.visitClass(t, find);
    }

    @Override
    public Tree visitMethod(MethodTree t, Position find) {
        long start = pos.getStartPosition(root, t);
        int line = (int) lineMap.getLineNumber(start);
        if (find.line == line - 1) {
            return getCurrentPath().getLeaf();
        }
        return super.visitMethod(t, find);
    }

    @Override
    public Tree visitVariable(VariableTree t, Position find) {
        long start = pos.getStartPosition(root, t);
        int line = (int) lineMap.getLineNumber(start);
        if (find.line == line - 1) {
            return getCurrentPath().getLeaf();
        }
        return super.visitVariable(t, find);
    }

    @Override
    public Tree reduce(Tree a, Tree b) {
        if (a != null) return a;
        else return b;
    }
}
