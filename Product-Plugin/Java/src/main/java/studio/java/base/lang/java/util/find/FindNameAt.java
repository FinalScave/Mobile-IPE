package studio.java.base.lang.java.util.find;

import studio.java.base.lang.java.compiler.CompileTask;

import org.openjdk.javax.lang.model.element.Name;
import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.IdentifierTree;
import org.openjdk.source.tree.MemberReferenceTree;
import org.openjdk.source.tree.MemberSelectTree;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.tree.NewClassTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.JavacTask;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.TreePathScanner;
import org.openjdk.source.util.Trees;

public class FindNameAt extends TreePathScanner<TreePath, Long> {
    private final JavacTask task;
    private CompilationUnitTree root;
    private ClassTree surroundingClass;

    public FindNameAt(CompileTask task) {
        this.task = task.task;
    }

    @Override
    public TreePath visitCompilationUnit(CompilationUnitTree t, Long find) {
        root = t;
        return super.visitCompilationUnit(t, find);
    }

    @Override
    public TreePath visitClass(ClassTree t, Long find) {
        ClassTree push = surroundingClass;
        surroundingClass = t;
        if (contains(t, t.getSimpleName(), find)) {
            surroundingClass = push;
            return getCurrentPath();
        }
        TreePath result = super.visitClass(t, find);
        surroundingClass = push;
        return result;
    }

    @Override
    public TreePath visitMethod(MethodTree t, Long find) {
        Name name = t.getName();
        if (name.contentEquals("<init>")) {
            name = surroundingClass.getSimpleName();
        }
        if (contains(t, name, find)) {
            return getCurrentPath();
        }
        return super.visitMethod(t, find);
    }

    @Override
    public TreePath visitIdentifier(IdentifierTree t, Long find) {
        if (contains(t, t.getName(), find)) {
            return getCurrentPath();
        }
        return super.visitIdentifier(t, find);
    }

    @Override
    public TreePath visitMemberSelect(MemberSelectTree t, Long find) {
        if (contains(t, t.getIdentifier(), find)) {
            return getCurrentPath();
        }
        return super.visitMemberSelect(t, find);
    }

    @Override
    public TreePath visitMemberReference(MemberReferenceTree t, Long find) {
        if (contains(t, t.getName(), find)) {
            return getCurrentPath();
        }
        return super.visitMemberReference(t, find);
    }

    @Override
    public TreePath visitVariable(VariableTree t, Long find) {
        if (contains(t, t.getName(), find)) {
            return getCurrentPath();
        }
        return super.visitVariable(t, find);
    }

    @Override
    public TreePath visitNewClass(NewClassTree t, Long find) {
        long start = Trees.instance(task).getSourcePositions().getStartPosition(root, t);
        long end = start + "new".length();
        if (start <= find && find < end) {
            return getCurrentPath();
        }
        return super.visitNewClass(t, find);
    }

    @Override
    public TreePath reduce(TreePath r1, TreePath r2) {
        if (r1 != null) return r1;
        return r2;
    }

    private boolean contains(Tree t, CharSequence name, long find) {
        SourcePositions pos = Trees.instance(task).getSourcePositions();
        int start = (int) pos.getStartPosition(root, t);
        int end = (int) pos.getEndPosition(root, t);
        if (start == -1 || end == -1) return false;
        start = FindHelper.findNameIn(root, name, start, end);
        end = start + name.length();
        if (start == -1 || end == -1) return false;
        return start <= find && find < end;
    }
}
