package studio.java.base.lang.java.engine.lens;

import com.rapid.api.lang.engine.lens.CodeLens;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;

import org.openjdk.javax.lang.model.element.Name;
import org.openjdk.source.tree.AnnotationTree;
import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.IdentifierTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.JavacTask;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreeScanner;
import org.openjdk.source.util.Trees;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

class FindCodeLenses extends TreeScanner<Void, List<CodeLens>> {
    private final JavacTask task;
    private CompilationUnitTree root;
    private List<CharSequence> qualifiedName = new ArrayList<>();

    FindCodeLenses(JavacTask task) {
        this.task = task;
    }

    @Override
    public Void visitCompilationUnit(CompilationUnitTree t, List<CodeLens> list) {
        String name = Objects.toString(t.getPackageName(), "");
        qualifiedName.add(name);
        root = t;
        return super.visitCompilationUnit(t, list);
    }

    @Override
    public Void visitClass(ClassTree t, List<CodeLens> list) {
        qualifiedName.add(t.getSimpleName());
        if (isTestClass(t)) {
            list.add(runAllTests(t));
        }
        Void result = super.visitClass(t, list);
        qualifiedName.remove(qualifiedName.size() - 1);
        return result;
    }

    @Override
    public Void visitMethod(MethodTree t, List<CodeLens> list) {
        if (isTestMethod(t)) {
            list.add(runTest(t));
        }
        return super.visitMethod(t, list);
    }

    private boolean isTestClass(ClassTree t) {
        for (Tree member : t.getMembers()) {
            if (!(member instanceof MethodTree)) continue;
            MethodTree method = (MethodTree) member;
            if (isTestMethod(method)) {
                return true;
            }
        }
        return false;
    }

    private boolean isTestMethod(MethodTree t) {
        for (AnnotationTree ann : t.getModifiers().getAnnotations()) {
            Tree type = ann.getAnnotationType();
            if (type instanceof IdentifierTree) {
                IdentifierTree id = (IdentifierTree) type;
                Name name = id.getName();
                if (name.contentEquals("Test") || name.contentEquals("org.junit.Test")) {
                    return true;
                }
            }
        }
        return false;
    }

    private CodeLens runAllTests(ClassTree t) {
        Range range = range(t);
        return new CodeLens(range, null);
    }

    private CodeLens runTest(MethodTree t) {
        Range range = range(t);
        return new CodeLens(range, null);
    }

    private Range range(Tree t) {
        SourcePositions pos = Trees.instance(task).getSourcePositions();
        LineMap lines = root.getLineMap();
        long start = pos.getStartPosition(root, t);
        long end = pos.getEndPosition(root, t);
        int startLine = (int) lines.getLineNumber(start);
        int startColumn = (int) lines.getColumnNumber(start);
        int endLine = (int) lines.getLineNumber(end);
        int endColumn = (int) lines.getColumnNumber(end);
        return new Range(new Position(startLine - 1, startColumn - 1), new Position(endLine - 1, endColumn - 1));
    }
}
