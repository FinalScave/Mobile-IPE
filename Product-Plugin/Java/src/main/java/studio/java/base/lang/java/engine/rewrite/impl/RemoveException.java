package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;
import studio.java.base.lang.java.util.find.FindHelper;

import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.type.DeclaredType;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.ExpressionTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.util.JavacTask;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

public class RemoveException implements WorkspaceRewrite {
    final String className, methodName;
    final String[] erasedParameterTypes;
    final String exceptionType;

    public RemoveException(String className, String methodName, String[] erasedParameterTypes, String exceptionType) {
        this.className = className;
        this.methodName = methodName;
        this.erasedParameterTypes = erasedParameterTypes;
        this.exceptionType = exceptionType;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        File file = compiler.findTypeDeclaration(className);
        try (CompileTask task = compiler.compile(file)) {
            ExecutableElement methodElement = FindHelper.findMethod(task, className, methodName, erasedParameterTypes);
            MethodTree methodTree = Trees.instance(task.task).getTree(methodElement);
            if (methodTree.getThrows().size() == 1) {
                TextEdit delete = removeEntireThrows(task.task, task.root(), methodTree);
                if (delete == TextEdit.NONE) return CANCELLED;
                TextEdit[] edits = {delete};
                return Collections.singletonMap(file, edits);
            }
            TextEdit[] edits = {removeSingleException(task.task, task.root(), methodTree)};
            return Collections.singletonMap(file, edits);
        }
    }

    private static final Pattern THROWS = Pattern.compile("\\s*\\bthrows\\b");

    private TextEdit removeEntireThrows(JavacTask task, CompilationUnitTree root, MethodTree method) {
        Trees trees = Trees.instance(task);
        SourcePositions pos = trees.getSourcePositions();
        int startMethod = (int) pos.getStartPosition(root, method);
        CharSequence contents;
        try {
            contents = root.getSourceFile().getCharContent(true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Matcher matcher = THROWS.matcher(contents);
        if (!matcher.find(startMethod)) {
            return TextEdit.NONE;
        }
        LineMap lines = root.getLineMap();
        int start = matcher.start();
        int startLine = (int) lines.getLineNumber(start);
        int startColumn = (int) lines.getColumnNumber(start);
        Position startPos = new Position(startLine - 1, startColumn - 1);
        ExpressionTree lastException = method.getThrows().get(method.getThrows().size() - 1);
        int end = (int) pos.getEndPosition(root, lastException);
        int endLine = (int) lines.getLineNumber(end);
        int endColumn = (int) lines.getColumnNumber(end);
        Position endPos = new Position(endLine - 1, endColumn - 1);
        return new TextEdit(new Range(startPos, endPos), "");
    }

    private TextEdit removeSingleException(JavacTask task, CompilationUnitTree root, MethodTree method) {
        int i = findNamedException(task, root, method);
        if (i == -1) return TextEdit.NONE;
        Trees trees = Trees.instance(task);
        SourcePositions pos = trees.getSourcePositions();
        ExpressionTree exn = method.getThrows().get(i);
        long start = pos.getStartPosition(root, exn);
        long end = pos.getEndPosition(root, exn);
        if (i == 0) {
            end = removeTrailingComma(root, end);
        } else {
            start = removeLeadingComma(root, start);
        }
        LineMap lines = root.getLineMap();
        int startLine = (int) lines.getLineNumber(start);
        int startColumn = (int) lines.getColumnNumber(start);
        Position startPos = new Position(startLine - 1, startColumn - 1);
        int endLine = (int) lines.getLineNumber(end);
        int endColumn = (int) lines.getColumnNumber(end);
        Position endPos = new Position(endLine - 1, endColumn - 1);
        return new TextEdit(new Range(startPos, endPos), "");
    }

    private int findNamedException(JavacTask task, CompilationUnitTree root, MethodTree method) {
        Trees trees = Trees.instance(task);
        for (int i = 0; i < method.getThrows().size(); i++) {
            ExpressionTree e = method.getThrows().get(i);
            TreePath path = trees.getPath(root, e);
            DeclaredType type = (DeclaredType) trees.getTypeMirror(path);
            TypeElement el = (TypeElement) type.asElement();
            if (el.getQualifiedName().contentEquals(exceptionType)) {
                return i;
            }
        }
        return -1;
    }

    private int removeLeadingComma(CompilationUnitTree root, long start) {
        CharSequence contents = contents(root);
        for (int i = (int) start; i > 0; i--) {
            if (contents.charAt(i) == ',') {
                return i;
            }
        }
        return -1;
    }

    private int removeTrailingComma(CompilationUnitTree root, long end) {
        CharSequence contents = contents(root);
        for (int i = (int) end; i < contents.length(); i++) {
            if (contents.charAt(i) == ',') {
                if (contents.charAt(i + 1) == ' ') {
                    return i + 2;
                } else {
                    return i + 1;
                }
            }
        }
        return -1;
    }

    private CharSequence contents(CompilationUnitTree root) {
        try {
            return root.getSourceFile().getCharContent(true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
