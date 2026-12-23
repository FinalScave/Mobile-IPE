package studio.java.base.lang.java.engine.completion;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.completion.CompletionItem;
import com.rapid.api.lang.engine.completion.CompletionItemKind;
import com.rapid.api.lang.engine.completion.CompletionResult;
import com.rapid.api.lang.engine.baseModel.TextEdit;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.ElementKind;
import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.type.ArrayType;
import org.openjdk.javax.lang.model.type.DeclaredType;
import org.openjdk.javax.lang.model.type.PrimitiveType;
import org.openjdk.javax.lang.model.type.TypeKind;
import org.openjdk.javax.lang.model.type.TypeMirror;
import org.openjdk.javax.lang.model.type.TypeVariable;
import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.tree.MemberSelectTree;
import org.openjdk.source.tree.Scope;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;
import org.openjdk.tools.javac.tree.Pretty;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Collections;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.hover.ShortTypePrinter;
import studio.java.base.lang.java.util.StringSearch;

public class MemberSelectCompletion extends AbstractCompletion {

    private CancellationToken token;

    public MemberSelectCompletion(CompilerService compiler) {
        super(compiler);
    }

    @Override
    public void complete(CompletionContext context, CompletionResult result, CancellationToken token) {
        if (token.isCancellationRequested) {
            return;
        }
        this.token = token;

        String partial = context.partial;
        Position position = context.position;
        CompileTask task = context.task;
        TreePath path = context.path;
        boolean endsWithParen = context.endsWithParen;
        Trees trees = Trees.instance(task.task);
        CompilationUnitTree root = task.root();
        MemberSelectTree select = (MemberSelectTree) path.getLeaf();
        path = new TreePath(path, select.getExpression());
        boolean isStatic = trees.getElement(path) instanceof TypeElement;
        TypeMirror type = trees.getTypeMirror(path);
        if (type instanceof ArrayType) {
            completeArrayMemberSelect(isStatic, result);
        } else if (type instanceof TypeVariable) {
            Scope scope = trees.getScope(path);
            completeTypeVariableMemberSelect(task, scope,
                    (TypeVariable) type, isStatic, partial, endsWithParen, result);
        } else if (type instanceof DeclaredType) {
            Scope scope = trees.getScope(path);
            completeDeclaredTypeMemberSelect(task, scope,
                    (DeclaredType) type, isStatic, partial, endsWithParen, result);
            addDebugLogSnippet(trees, root, select, partial, position, result);
            addArgSnippet(trees, root, select, partial, position, result);
            addVarSnippet(trees, root, select, type, partial, position, result);
        } else if (type instanceof PrimitiveType) {
            PrimitiveType primitiveType = (PrimitiveType) type;
            if (primitiveType.getKind() == TypeKind.INT) {
                addForIndexSnippet(trees, root, select, partial, position, result);
            }
            addDebugLogSnippet(trees, root, select, partial, position, result);
            addArgSnippet(trees, root, select, partial, position, result);
            addVarSnippet(trees, root, select, type, partial, position, result);
        }
    }

    private void completeArrayMemberSelect(boolean isStatic, CompletionResult result) {
        if (!isStatic) {
            result.add(keyword("length"));
        }
    }

    private void completeTypeVariableMemberSelect(
            CompileTask task, Scope scope, TypeVariable type,
            boolean isStatic, String partial, boolean endsWithParen, CompletionResult result) {
        if (token.isCancellationRequested) {
            return;
        }
        if (type.getUpperBound() instanceof DeclaredType) {
            completeDeclaredTypeMemberSelect(
                    task, scope, (DeclaredType) type.getUpperBound(),
                    isStatic, partial, endsWithParen, result);
        } else if (type.getUpperBound() instanceof TypeVariable) {
            completeTypeVariableMemberSelect(
                    task, scope, (TypeVariable) type.getUpperBound(),
                    isStatic, partial, endsWithParen, result);
        }
    }

    private void completeDeclaredTypeMemberSelect(
            CompileTask task, Scope scope, DeclaredType type,
            boolean isStatic, String partial, boolean endsWithParen, CompletionResult result) {
        if (token.isCancellationRequested) {
            return;
        }
        Trees trees = Trees.instance(task.task);
        TypeElement typeElement = (TypeElement) type.asElement();
        for (Element member : task.task.getElements().getAllMembers(typeElement)) {
            if (member.getKind() == ElementKind.CONSTRUCTOR) continue;
            if (!StringSearch.matchesPartialName(member.getSimpleName(), partial)) continue;
            if (!trees.isAccessible(scope, member, type)) continue;
            if (isStatic != member.getModifiers().contains(Modifier.STATIC)) continue;
            if (member.getKind() == ElementKind.METHOD) {
                result.add(method((ExecutableElement) member, !endsWithParen));
            } else {
                result.add(item(task, member));
            }
        }
        if (isStatic) {
            if (StringSearch.matchesPartialName("class", partial)) {
                result.add(keyword("class"));
            }
        }
        if (isStatic && isEnclosingClass(type, scope)) {
            if (StringSearch.matchesPartialName("this", partial)) {
                result.add(keyword("this"));
            }
            if (StringSearch.matchesPartialName("super", partial)) {
                result.add(keyword("super"));
            }
        }
    }

    private boolean isEnclosingClass(DeclaredType type, Scope start) {
        for (Scope s : ScopeHelper.fastScopes(start)) {
            // If we reach a static method, stop looking
            ExecutableElement method = s.getEnclosingMethod();
            if (method != null && method.getModifiers().contains(Modifier.STATIC)) {
                return false;
            }
            // If we find the enclosing class
            TypeElement thisElement = s.getEnclosingClass();
            if (thisElement != null && thisElement.asType().equals(type)) {
                return true;
            }
            // If the enclosing class is static, stop looking
            if (thisElement != null && thisElement.getModifiers().contains(Modifier.STATIC)) {
                return false;
            }
        }
        return false;
    }

    private void addForIndexSnippet(Trees trees, CompilationUnitTree root, MemberSelectTree access,
                                    String partial, Position position, CompletionResult result) {
        if (token.isCancellationRequested) {
            return;
        }
        if (!StringSearch.matchesPartialName("fori", partial)) {
            return;
        }
        try {
            TextEdit edit = new TextEdit();
            StringWriter writer = new StringWriter();
            Pretty pretty = new Pretty(writer, true);
            pretty.print(access.getExpression());
            edit.newText = "for(int ${1:i} = 0;$1 < " + writer + ";$1++) {\n    $0\n}";
            Range range = new Range();
            LineMap lineMap = root.getLineMap();
            SourcePositions positions = trees.getSourcePositions();
            long startIndex = positions.getStartPosition(root, access);
            int startLine = (int) lineMap.getLineNumber(startIndex) - 1;
            int startColumn = (int) lineMap.getColumnNumber(startIndex) - 1;
            range.start = new Position(startLine, startColumn);
            range.end = position;
            edit.range = range;
            CompletionItem item = new CompletionItem();
            item.label = "fori";
            item.detail = "快捷代码";
            item.insertText = "";
            item.kind = CompletionItemKind.Snippet;
            item.additionalTextEdits = Collections.singletonList(edit);
            result.add(item);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void addDebugLogSnippet(Trees trees, CompilationUnitTree root, MemberSelectTree access,
                                    String partial, Position position, CompletionResult result) {
        if (token.isCancellationRequested) {
            return;
        }
        if (!StringSearch.matchesPartialName("sout", partial)) {
            return;
        }
        try {
            TextEdit edit = new TextEdit();
            StringWriter writer = new StringWriter();
            Pretty pretty = new Pretty(writer, true);
            pretty.print(access.getExpression());
            edit.newText = "System.out.println(" + writer + ");$0";
            Range range = new Range();
            LineMap lineMap = root.getLineMap();
            SourcePositions positions = trees.getSourcePositions();
            long startIndex = positions.getStartPosition(root, access);
            int startLine = (int) lineMap.getLineNumber(startIndex) - 1;
            int startColumn = (int) lineMap.getColumnNumber(startIndex) - 1;
            range.start = new Position(startLine, startColumn);
            range.end = position;
            edit.range = range;
            CompletionItem item = new CompletionItem();
            item.label = "sout";
            item.detail = "快捷代码";
            item.insertText = "";
            item.kind = CompletionItemKind.Snippet;
            item.additionalTextEdits = Collections.singletonList(edit);
            result.add(item);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void addArgSnippet(Trees trees, CompilationUnitTree root, MemberSelectTree access,
                               String partial, Position position, CompletionResult result) {
        if (token.isCancellationRequested) {
            return;
        }
        if (!StringSearch.matchesPartialName("arg", partial)) {
            return;
        }
        try {
            TextEdit edit = new TextEdit();
            StringWriter writer = new StringWriter();
            Pretty pretty = new Pretty(writer, true);
            pretty.print(access.getExpression());
            edit.newText = "${1:method}(" + writer + ")$0";
            Range range = new Range();
            LineMap lineMap = root.getLineMap();
            SourcePositions positions = trees.getSourcePositions();
            long startIndex = positions.getStartPosition(root, access);
            int startLine = (int) lineMap.getLineNumber(startIndex) - 1;
            int startColumn = (int) lineMap.getColumnNumber(startIndex) - 1;
            range.start = new Position(startLine, startColumn);
            range.end = position;
            edit.range = range;
            CompletionItem item = new CompletionItem();
            item.label = "arg";
            item.detail = "快捷代码";
            item.insertText = "";
            item.kind = CompletionItemKind.Snippet;
            item.additionalTextEdits = Collections.singletonList(edit);
            result.add(item);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void addVarSnippet(Trees trees, CompilationUnitTree root, MemberSelectTree select,
                               TypeMirror type, String partial, Position position, CompletionResult result) {
        if (token.isCancellationRequested) {
            return;
        }
        if (!StringSearch.matchesPartialName("var", partial)) {
            return;
        }
        try {
            TextEdit edit = new TextEdit();
            StringWriter writer = new StringWriter();
            Pretty pretty = new Pretty(writer, true);
            pretty.print(select.getExpression());
            String varType = ShortTypePrinter.NO_PACKAGE.print(type);
            String varName = Character.toLowerCase(varType.charAt(0)) + varType.substring(1);
            edit.newText = varType + " ${1:" + varName + "} = " + writer + ";";
            Range range = new Range();
            LineMap lineMap = root.getLineMap();
            SourcePositions positions = trees.getSourcePositions();
            long startIndex = positions.getStartPosition(root, select);
            int startLine = (int) lineMap.getLineNumber(startIndex) - 1;
            int startColumn = (int) lineMap.getColumnNumber(startIndex) - 1;
            range.start = new Position(startLine, startColumn);
            range.end = position;
            edit.range = range;
            CompletionItem item = new CompletionItem();
            item.label = "var";
            item.detail = "快捷代码";
            item.insertText = "";
            item.kind = CompletionItemKind.Snippet;
            item.additionalTextEdits = Collections.singletonList(edit);
            result.add(item);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
