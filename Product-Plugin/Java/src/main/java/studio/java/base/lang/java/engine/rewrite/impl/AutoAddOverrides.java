package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;
import studio.java.base.lang.java.engine.rewrite.util.FindMissingOverride;

import org.openjdk.source.tree.LineMap;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

public class AutoAddOverrides implements WorkspaceRewrite {
    private final File file;

    public AutoAddOverrides(File file) {
        this.file = file;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        try (CompileTask task = compiler.compile(file)) {
            List<TreePath> missing = new ArrayList<TreePath>();
            new FindMissingOverride(task.task).scan(task.root(), missing);
            List<TextEdit> list = addOverrides(task, missing);
            return Collections.singletonMap(file, list.toArray(new TextEdit[0]));
        }
    }

    private List<TextEdit> addOverrides(CompileTask task, List<TreePath> missing) {
        List<TextEdit> edits = new ArrayList<TextEdit>();
        SourcePositions pos = Trees.instance(task.task).getSourcePositions();
        for (TreePath t : missing) {
            LineMap lines = t.getCompilationUnit().getLineMap();
            long methodStart = pos.getStartPosition(t.getCompilationUnit(), t.getLeaf());
            long insertLine = lines.getLineNumber(methodStart);
            long indent = methodStart - lines.getPosition(insertLine, 0);
            StringBuilder insertText = new StringBuilder();
            for (int i = 0; i < indent; i++) insertText.append(' ');
            insertText.append("@Override");
            insertText.append('\n');
            Position insertPosition = new Position((int) insertLine - 1, 0);
            TextEdit insert = new TextEdit(new Range(insertPosition, insertPosition), insertText.toString());
            edits.add(insert);
        }
        return edits;
    }
}
