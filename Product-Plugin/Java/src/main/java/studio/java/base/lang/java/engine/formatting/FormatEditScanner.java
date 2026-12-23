package studio.java.base.lang.java.engine.formatting;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

import org.openjdk.source.tree.BlockTree;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.ExpressionStatementTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreeScanner;
import org.openjdk.source.util.Trees;

import java.util.List;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.engine.rewrite.util.EditHelper;

public class FormatEditScanner extends TreeScanner<Void, List<TextEdit>> {

    private SourcePositions pos;
    private CompilationUnitTree root;
    private LineMap lineMap;
    private int indent;

    public FormatEditScanner(CompileTask task, CompilationUnitTree root, int indent) {
        this.pos = Trees.instance(task.task).getSourcePositions();
        this.root = root;
        this.lineMap = root.getLineMap();
        this.indent = indent;
    }

    @Override
    public Void visitExpressionStatement(ExpressionStatementTree t, List<TextEdit> edits) {
        long start = pos.getStartPosition(root, t);
        int line = (int) lineMap.getLineNumber(start) - 1;
        int column = (int) lineMap.getColumnNumber(start) - 1;
        if (column > indent) {
            TextEdit edit = new TextEdit();
            edit.newText = "";
            edit.range = new Range(new Position(line, indent), new Position(line, column));
            edits.add(edit);
        } else if (column < indent) {
            TextEdit edit = new TextEdit();
            edit.newText = EditHelper.printSpace(indent - column);
            edit.range = new Range(new Position(line, column), null);
            edits.add(edit);
        }
        return super.visitExpressionStatement(t, edits);
    }

    @Override
    public Void visitBlock(BlockTree t, List<TextEdit> edits) {
        indent += 4;
        Void unused = super.visitBlock(t, edits);
        indent -= 4;
        return unused;
    }
}
