package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.util.FindUsedImports;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;

import org.openjdk.javax.tools.Diagnostic;
import org.openjdk.javax.tools.JavaFileObject;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.ImportTree;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

public class AutoFixImports implements WorkspaceRewrite {
    final File file;

    public AutoFixImports(File file) {
        this.file = file;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        LOG.info("Fix imports in " + file + "...");
        try (CompileTask task = compiler.compile(file)) {
            Set<String> used = usedImports(task);
            Set<String> unresolved = unresolvedNames(task);
            Map<String, String> resolved = resolveNames(compiler, unresolved);
            List<String> all = new ArrayList<>();
            all.addAll(used);
            all.addAll(resolved.values());
            Collections.sort(all, String::compareTo);
            List<TextEdit> edits = new ArrayList<>(deleteImports(task));
            edits.add(insertImports(task, all));
            return Collections.singletonMap(file, edits.toArray(new TextEdit[0]));
        }
    }

    private Set<String> usedImports(CompileTask task) {
        Set<String> used = new HashSet<String>();
        new FindUsedImports(task.task).scan(task.root(), used);
        return used;
    }

    private Set<String> unresolvedNames(CompileTask task) {
        Set<String> names = new HashSet<String>();
        for (Diagnostic<? extends JavaFileObject> d : task.diagnostics) {
            if (!d.getCode().equals("compiler.err.cant.resolve.location")) continue;
            if (!d.getSource().toUri().equals(file.toURI())) continue;
            int start = (int) d.getStartPosition();
            int end = (int) d.getEndPosition();
            CharSequence contents;
            try {
                contents = d.getSource().getCharContent(true);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            String name = contents.subSequence(start, end).toString();
            if (!name.matches("[A-Z]\\w+")) continue;
            names.add(name);
        }
        return names;
    }

    private Map<String, String> resolveNames(CompilerService compiler, Set<String> unresolved) {
        Map<String, String> resolved = new HashMap<String, String>();
        Set<String> alreadyImported = compiler.imports();
        for (String className : unresolved) {
            List<String> candidates = new ArrayList<String>();
            for (String i : alreadyImported) {
                if (i.endsWith("." + className)) {
                    candidates.add(i);
                }
            }
            if (candidates.isEmpty()) continue;
            if (candidates.size() > 1) {
                LOG.warning("..." + className + " is ambiguous between " + String.join(", ", candidates));
                continue;
            }
            LOG.info("...resolve " + className + " to " + candidates.get(0));
            resolved.put(className, candidates.get(0));
        }
        // TODO import my own classes
        return resolved;
    }

    private List<TextEdit> deleteImports(CompileTask task) {
        List<TextEdit> edits = new ArrayList<TextEdit>();
        SourcePositions pos = Trees.instance(task.task).getSourcePositions();
        CompilationUnitTree root = task.root();
        for (ImportTree i : root.getImports()) {
            if (i.isStatic()) continue;
            long start = pos.getStartPosition(root, i);
            long end = pos.getEndPosition(root, i);
            int startLine = (int) root.getLineMap().getLineNumber(start) - 1;
            int startColumn = (int) root.getLineMap().getColumnNumber(start) - 1;
            int endLine = (int) root.getLineMap().getLineNumber(end) - 1;
            int endColumn = (int) root.getLineMap().getColumnNumber(end) - 1;
            TextEdit delete = new TextEdit(
                    new Range(
                            new Position(startLine, startColumn),
                            new Position(endLine, endColumn)
                    ),
                    ""
            );
            edits.add(delete);
        }
        return edits;
    }

    private TextEdit insertImports(CompileTask task, List<String> qualifiedNames) {
        Position pos = insertPosition(task);
        StringBuilder text = new StringBuilder();
        for (String i : qualifiedNames) {
            text.append("import ").append(i).append(";\n");
        }
        return new TextEdit(new Range(pos, null), text.toString());
    }

    private Position insertPosition(CompileTask task) {
        SourcePositions pos = Trees.instance(task.task).getSourcePositions();
        CompilationUnitTree root = task.root();
        // If there are imports, use the start of the first import as the insert position
        for (ImportTree i : root.getImports()) {
            if (!i.isStatic()) {
                long start = pos.getStartPosition(root, i);
                int line = (int) root.getLineMap().getLineNumber(start);
                return new Position(line - 1, 0);
            }
        }
        // If there are no imports, insert after the package declaration
        if (root.getPackage() != null) {
            long end = pos.getEndPosition(root, root.getPackage());
            int line = (int) root.getLineMap().getLineNumber(end) + 1;
            return new Position(line - 1, 0);
        }
        // If there are no imports and no package, insert at the top of the file
        return new Position(0, 0);
    }

    private static final Logger LOG = Logger.getLogger("main");
}
