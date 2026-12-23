package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.compiler.ParseTask;
import studio.java.base.lang.java.engine.rewrite.util.FindVariableAt;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;

import org.openjdk.source.tree.ExpressionTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.util.Collections;
import java.util.Map;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

public class ConvertVariableToStatement implements WorkspaceRewrite {
    final File file;
    final int position;

    public ConvertVariableToStatement(File file, int position) {
        this.file = file;
        this.position = position;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        ParseTask task = compiler.parse(file);
        Trees trees = Trees.instance(task.task);
        SourcePositions pos = trees.getSourcePositions();
        LineMap lines = task.root.getLineMap();
        VariableTree variable = findVariable(task, position);
        if (variable == null) {
            return CANCELLED;
        }
        ExpressionTree expression = variable.getInitializer();
        if (expression == null) {
            return CANCELLED;
        }
        if (!isExpressionStatement(expression)) {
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
        Range delete = new Range(startPos, endPos);
        TextEdit edit = new TextEdit(delete, "");
        TextEdit[] edits = {edit};
        return Collections.singletonMap(file, edits);
    }

    static VariableTree findVariable(ParseTask task, int position) {
        return new FindVariableAt(task.task).scan(task.root, position);
    }

    /** https://docs.oracle.com/javase/specs/jls/se13/html/jls-14.html#jls-14.8 */
    static boolean isExpressionStatement(Tree t) {
        switch (t.getKind()) {
            case ASSIGNMENT:
            case PREFIX_INCREMENT:
            case PREFIX_DECREMENT:
            case POSTFIX_INCREMENT:
            case POSTFIX_DECREMENT:
            case METHOD_INVOCATION:
            case NEW_CLASS:
                return true;
            default:
                return false;
        }
    }
}
