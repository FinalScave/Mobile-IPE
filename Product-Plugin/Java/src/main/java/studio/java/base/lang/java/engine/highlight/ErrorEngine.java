package studio.java.base.lang.java.engine.highlight;

import android.util.ArrayMap;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.lint.Diagnostic;
import com.rapid.api.lang.engine.lint.DiagnosticSeverity;
import com.rapid.api.lang.engine.lint.DiagnosticTag;
import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.file.JavaFileStore;
import studio.java.base.lang.java.util.RangeHelper;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.Name;
import org.openjdk.javax.tools.JavaFileObject;
import org.openjdk.source.tree.BlockTree;
import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ErrorEngine {
    final CompileTask task;

    public ErrorEngine(CompileTask task) {
        this.task = task;
    }

    public ErrorParams[] errors() {
        ErrorParams[] result = new ErrorParams[task.roots.size()];
        for (int i = 0; i < task.roots.size(); i++) {
            CompilationUnitTree root = task.roots.get(i);
            result[i] = new ErrorParams();
            result[i].uri = root.getSourceFile().toUri();
            result[i].diagnostics.addAll(compilerErrors(root));
            result[i].diagnostics.addAll(unusedWarnings(root));
            result[i].diagnostics.addAll(notThrownWarnings(root));
            result[i].diagnostics.addAll(typos(root));
        }
        return result;
    }

    public ErrorParams error(CompilationUnitTree root) {
        ErrorParams params = new ErrorParams();
        params.uri = root.getSourceFile().toUri();
        params.diagnostics.addAll(compilerErrors(root));
        params.diagnostics.addAll(unusedWarnings(root));
        params.diagnostics.addAll(notThrownWarnings(root));
        params.diagnostics.addAll(typos(root));
        return params;
    }

    private List<Diagnostic> typos(CompilationUnitTree root) {
        List<Diagnostic> result = new ArrayList<>();
        Map<TreePath, String> typos = new ArrayMap<>();
        new CheckTypos().scan(root, typos);
        for (Map.Entry<TreePath, String> entry : typos.entrySet()) {
            TreePath path = entry.getKey();
            Trees trees = Trees.instance(task.task);
            String name = entry.getValue();
            Diagnostic d = new Diagnostic();
            d.message = String.format("Typo: in word '%s'", name);
            d.range = RangeHelper.find(trees, path, name);
            d.code = "typo";
            d.severity = DiagnosticSeverity.TYPO;
            d.tags = new ArrayList<>(DiagnosticTag.UNNECESSARY);
            result.add(d);
        }
        return result;
    }

    private List<Diagnostic> compilerErrors(CompilationUnitTree root) {
        List<Diagnostic> result = new ArrayList<>();
        for (org.openjdk.javax.tools.Diagnostic<? extends JavaFileObject> d : task.diagnostics) {
            if (d.getSource() == null || !d.getSource().toUri().equals(root.getSourceFile().toUri())) {
                continue;
            }
            if (d.getStartPosition() == -1 || d.getEndPosition() == -1) {
                continue;
            }
            if ("compiler.err.cant.access".equals(d.getCode())) {
                continue;
            }
            result.add(lspDiagnostic(d, root.getLineMap()));
        }
        return result;
    }

    private List<Diagnostic> unusedWarnings(CompilationUnitTree root) {
        List<Diagnostic> result = new ArrayList<>();
        try {
            WarnUnused warnUnused = new WarnUnused(task.task);
            warnUnused.scan(root, null);
            for (Element unusedEl : warnUnused.notUsed()) {
                result.add(warnUnused(unusedEl));
            }
        } catch (Throwable ignore) {

        }
        return result;
    }

    private List<Diagnostic> notThrownWarnings(CompilationUnitTree root) {
        List<Diagnostic> result = new ArrayList<>();
        try {
            Map<TreePath, String> notThrown = new HashMap<TreePath, String>();
            new WarnNotThrown(task.task).scan(root, notThrown);
            for (TreePath location : notThrown.keySet()) {
                result.add(warnNotThrown(notThrown.get(location), location));
            }
        } catch (Throwable ignore) {

        }
        return result;
    }

    /**
     * lspDiagnostic(d, lines) converts d to LSP format, with its position shifted appropriately for the latest version
     * of the file.
     */
    private Diagnostic lspDiagnostic(org.openjdk.javax.tools.Diagnostic<? extends JavaFileObject> d, LineMap lines) {
        long start = d.getStartPosition();
        long end = d.getEndPosition();
        int startLine = (int) lines.getLineNumber(start);
        int startColumn = (int) lines.getColumnNumber(start);
        int endLine = (int) lines.getLineNumber(end);
        int endColumn = (int) lines.getColumnNumber(end);
        int startIndex = (int) lines.getPosition(startLine, startColumn);
        int endIndex = (int) lines.getPosition(endLine, endColumn);
        int severity = severity(d.getKind());
        String code = d.getCode();
        String message = d.getMessage(null);
        Diagnostic result = new Diagnostic();
        result.severity = severity;
        result.code = code;
        result.message = message;
        result.range = new Range(
                new Position(startLine - 1, startColumn - 1, startIndex),
                new Position(endLine - 1, endColumn - 1, endIndex)
        );
        return result;
    }

    private int severity(org.openjdk.javax.tools.Diagnostic.Kind kind) {
        switch (kind) {
            case ERROR:
                return DiagnosticSeverity.ERROR;
            case WARNING:
            case MANDATORY_WARNING:
                return DiagnosticSeverity.WARNING;
            case NOTE:
                return DiagnosticSeverity.INFO;
            case OTHER:
            default:
                return DiagnosticSeverity.HINT;
        }
    }

    private Diagnostic warnNotThrown(String name, TreePath path) {
        Trees trees = Trees.instance(task.task);
        SourcePositions pos = trees.getSourcePositions();
        CompilationUnitTree root = path.getCompilationUnit();
        long start = pos.getStartPosition(root, path.getLeaf());
        long end = pos.getEndPosition(root, path.getLeaf());
        Diagnostic d = new Diagnostic();
        d.message = String.format("'%s' 未被抛出", name);
        d.range = RangeHelper.range(root, start, end);
        d.code = "unused_throws";
        d.severity = DiagnosticSeverity.INFO;
        d.tags = new ArrayList<>(DiagnosticTag.UNNECESSARY);
        return d;
    }

    private Diagnostic warnUnused(Element unusedEl) {
        Trees trees = Trees.instance(task.task);
        TreePath path = trees.getPath(unusedEl);
        if (path == null) {
            throw new RuntimeException(unusedEl + " has no path");
        }
        CompilationUnitTree root = path.getCompilationUnit();
        Tree leaf = path.getLeaf();
        SourcePositions pos = trees.getSourcePositions();
        int start = (int) pos.getStartPosition(root, leaf);
        int end = (int) pos.getEndPosition(root, leaf);
        if (leaf instanceof VariableTree) {
            VariableTree v = (VariableTree) leaf;
            int offset = (int) pos.getEndPosition(root, v.getType());
            if (offset != -1) {
                start = offset;
            }
        }
        File file = new File(root.getSourceFile().toUri());
        String contents = JavaFileStore.contents(file);
        Name name = unusedEl.getSimpleName();
        if (name.contentEquals("<init>")) {
            name = unusedEl.getEnclosingElement().getSimpleName();
        }
        CharSequence region = contents.subSequence(start, end);
        Matcher matcher = Pattern.compile("\\b" + name + "\\b").matcher(region);
        if (matcher.find()) {
            start += matcher.start();
            end = start + name.length();
        }
        String message = String.format("'%s' 未被使用", name);
        String code;
        int severity;
        if (leaf instanceof VariableTree) {
            Tree parent = path.getParentPath().getLeaf();
            if (parent instanceof MethodTree) {
                code = "unused_param";
                severity = DiagnosticSeverity.HINT;
            } else if (parent instanceof BlockTree) {
                code = "unused_local";
                severity = DiagnosticSeverity.INFO;
            } else if (parent instanceof ClassTree) {
                code = "unused_field";
                severity = DiagnosticSeverity.INFO;
            } else {
                code = "unused_other";
                severity = DiagnosticSeverity.HINT;
            }
        } else if (leaf instanceof MethodTree) {
            code = "unused_method";
            severity = DiagnosticSeverity.INFO;
        } else if (leaf instanceof ClassTree) {
            code = "unused_class";
            severity = DiagnosticSeverity.INFO;
        } else {
            code = "unused_other";
            severity = DiagnosticSeverity.INFO;
        }
        return lspWarnUnused(severity, code, message, start, end, root);
    }

    private static Diagnostic lspWarnUnused(
            int severity, String code, String message, int start, int end, CompilationUnitTree root) {
        Diagnostic result = new Diagnostic();
        result.severity = severity;
        result.code = code;
        result.message = message;
        result.tags = new ArrayList<>(DiagnosticTag.UNNECESSARY);
        result.range = RangeHelper.range(root, start, end);
        return result;
    }
}
