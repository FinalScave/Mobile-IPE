package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.compiler.ParseTask;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;

import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.source.tree.ExpressionTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.util.Collections;
import java.util.Map;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

public class ConvertFieldToBlock implements WorkspaceRewrite {
    final File file;
    final int position;

    public ConvertFieldToBlock(File file, int position) {
        this.file = file;
        this.position = position;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        ParseTask task = compiler.parse(file);
        Trees trees = Trees.instance(task.task);
        SourcePositions pos = trees.getSourcePositions();
        LineMap lines = task.root.getLineMap();
        VariableTree variable = ConvertVariableToStatement.findVariable(task, position);
        if (variable == null) {
            return CANCELLED;
        }
        ExpressionTree expression = variable.getInitializer();
        if (!ConvertVariableToStatement.isExpressionStatement(expression)) {
            return CANCELLED;
        }
        long start = pos.getStartPosition(task.root, variable);
        long end = pos.getStartPosition(task.root, expression);
        int startLine = (int) lines.getLineNumber(start);
        int startColumn = (int) lines.getColumnNumber(start);
        Position startPos = new Position(startLine - 1, startColumn - 1);
        int endLine = (int) lines.getLineNumber(end);
        int endColumn = (int) lines.getColumnNumber(end);
        Position endPos = new Position(endLine - 1, endColumn - 1);
        Range deleteLhs = new Range(startPos, endPos);
        TextEdit fixLhs = new TextEdit(deleteLhs, "{ ");
        if (variable.getModifiers().getFlags().contains(Modifier.STATIC)) {
            fixLhs.newText = "static { ";
        }
        long right = pos.getEndPosition(task.root, variable);
        int rightLine = (int) lines.getLineNumber(right);
        int rightColumn = (int) lines.getColumnNumber(right);
        Position rightPos = new Position(rightLine - 1, rightColumn - 1);
        Range insertRight = new Range(rightPos, rightPos);
        TextEdit fixRhs = new TextEdit(insertRight, " }");
        TextEdit[] edits = {fixLhs, fixRhs};
        return Collections.singletonMap(file, edits);
    }
}
