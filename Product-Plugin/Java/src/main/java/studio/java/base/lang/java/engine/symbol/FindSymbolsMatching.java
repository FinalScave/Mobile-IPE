package studio.java.base.lang.java.engine.symbol;

import com.rapid.framework.data.document.Location;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.symbol.SymbolInfo;
import com.rapid.api.lang.engine.symbol.SymbolKind;
import com.rapid.framework.vfs.local.LocalVirtualFile;

import studio.java.base.lang.java.compiler.ParseTask;
import studio.java.base.lang.java.util.StringSearch;

import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePathScanner;
import org.openjdk.source.util.Trees;

import java.net.URI;
import java.util.List;
import java.util.Objects;

class FindSymbolsMatching extends TreePathScanner<Void, List<SymbolInfo>> {

    private final ParseTask task;
    private final String query;
    private CompilationUnitTree root;
    private CharSequence containerName;

    FindSymbolsMatching(ParseTask task, String query) {
        this.task = task;
        this.query = query;
    }

    @Override
    public Void visitCompilationUnit(CompilationUnitTree t, List<SymbolInfo> list) {
        root = t;
        containerName = Objects.toString(t.getPackageName(), "");
        return super.visitCompilationUnit(t, list);
    }

    @Override
    public Void visitClass(ClassTree t, List<SymbolInfo> list) {
        if (StringSearch.matchesTitleCase(t.getSimpleName(), query)) {
            SymbolInfo info = new SymbolInfo();
            info.name = t.getSimpleName().toString();
            info.kind = asSymbolKind(t.getKind());
            info.location = location(t);
            info.containerName = containerName.toString();
            list.add(info);
        }
        CharSequence push = containerName;
        containerName = t.getSimpleName();
        super.visitClass(t, list);
        containerName = push;
        return null;
    }

    @Override
    public Void visitMethod(MethodTree t, List<SymbolInfo> list) {
        if (StringSearch.matchesTitleCase(t.getName(), query)) {
            SymbolInfo info = new SymbolInfo();
            info.name = t.getName().toString();
            info.kind = asSymbolKind(t.getKind());
            info.location = location(t);
            info.containerName = containerName.toString();
            list.add(info);
        }
        CharSequence push = containerName;
        containerName = t.getName();
        super.visitMethod(t, list);
        containerName = push;
        return null;
    }

    @Override
    public Void visitVariable(VariableTree t, List<SymbolInfo> list) {
        if (getCurrentPath().getParentPath().getLeaf() instanceof ClassTree
                && StringSearch.matchesTitleCase(t.getName(), query)) {
            SymbolInfo info = new SymbolInfo();
            info.name = t.getName().toString();
            info.kind = asSymbolKind(t.getKind());
            info.location = location(t);
            info.containerName = containerName.toString();
            list.add(info);
        }
        CharSequence push = containerName;
        containerName = t.getName();
        super.visitVariable(t, list);
        containerName = push;
        return null;
    }

    private static Integer asSymbolKind(Tree.Kind k) {
        switch (k) {
            case ANNOTATION_TYPE:
            case CLASS:
                return SymbolKind.CLASS;
            case ENUM:
                return SymbolKind.ENUM;
            case INTERFACE:
                return SymbolKind.INTERFACE;
            case METHOD:
                return SymbolKind.METHOD;
            case TYPE_PARAMETER:
                return SymbolKind.TYPE_PARAMETER;
            case VARIABLE:
                // This method is used for symbol-search functionality,
                // where we only return fields, not local variables
                return SymbolKind.FIELD;
            default:
                return null;
        }
    }

    private Location location(Tree t) {
        Trees trees = Trees.instance(task.task);
        SourcePositions pos = trees.getSourcePositions();
        LineMap lines = task.root.getLineMap();
        long start = pos.getStartPosition(root, t);
        long end = pos.getEndPosition(root, t);
        int startLine = (int) lines.getLineNumber(start);
        int startColumn = (int) lines.getColumnNumber(start);
        int endLine = (int) lines.getLineNumber(end);
        int endColumn = (int) lines.getColumnNumber(end);
        Range range = new Range(new Position(startLine - 1, startColumn - 1), new Position(endLine - 1, endColumn - 1));
        URI uri = root.getSourceFile().toUri();
        return new Location(new LocalVirtualFile(uri), range);
    }
}
