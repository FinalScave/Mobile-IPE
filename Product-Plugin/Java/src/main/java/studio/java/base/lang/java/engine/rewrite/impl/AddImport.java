package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.compiler.ParseTask;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;

import org.openjdk.source.tree.ImportTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

public class AddImport implements WorkspaceRewrite {
    final File file;
    final String className;

    public AddImport(File file, String className) {
        this.file = file;
        this.className = className;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        ParseTask task = compiler.parse(file);
        Position point = insertPosition(task);
        String text = "import " + className + ";\n";
        TextEdit[] edits = {new TextEdit(new Range(point, point), text)};
        return Collections.singletonMap(file, edits);
    }

    private Position insertPosition(ParseTask task) {
        List<? extends ImportTree> imports = task.root.getImports();
        for (ImportTree i : imports) {
            String next = i.getQualifiedIdentifier().toString();
            if (className.compareTo(next) < 0) {
                return insertBefore(task, i);
            }
        }
        if (!imports.isEmpty()) {
            ImportTree last = imports.get(imports.size() - 1);
            return insertAfter(task, last);
        }
        if (task.root.getPackage() != null) {
            return insertAfter(task, task.root.getPackage());
        }
        return new Position(0, 0);
    }

    private Position insertBefore(ParseTask task, Tree i) {
        SourcePositions pos = Trees.instance(task.task).getSourcePositions();
        long offset = pos.getStartPosition(task.root, i);
        int line = (int) task.root.getLineMap().getLineNumber(offset);
        return new Position(line - 1, 0);
    }

    private Position insertAfter(ParseTask task, Tree i) {
        SourcePositions pos = Trees.instance(task.task).getSourcePositions();
        long offset = pos.getStartPosition(task.root, i);
        int line = (int) task.root.getLineMap().getLineNumber(offset);
        return new Position(line, 0);
    }
}
