package studio.java.base.lang.java.engine.completion;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.completion.CompletionResult;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.ElementKind;
import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.type.ArrayType;
import org.openjdk.javax.lang.model.type.DeclaredType;
import org.openjdk.javax.lang.model.type.TypeMirror;
import org.openjdk.javax.lang.model.type.TypeVariable;
import org.openjdk.source.tree.MemberReferenceTree;
import org.openjdk.source.tree.Scope;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.util.StringSearch;

public class MemberReferenceCompletion extends AbstractCompletion {

    private CancellationToken token;

    public MemberReferenceCompletion(CompilerService compiler) {
        super(compiler);
    }

    @Override
    public void complete(CompletionContext context, CompletionResult result, CancellationToken token) {
        if (token.isCancellationRequested) {
            return;
        }
        this.token = token;

        String partial = context.partial;
        CompileTask task = context.task;
        TreePath path = context.path;
        Trees trees = Trees.instance(task.task);
        MemberReferenceTree select = (MemberReferenceTree) path.getLeaf();
        path = new TreePath(path, select.getQualifierExpression());
        Element element = trees.getElement(path);
        boolean isStatic = element instanceof TypeElement;
        Scope scope = trees.getScope(path);
        TypeMirror type = trees.getTypeMirror(path);
        if (type instanceof ArrayType) {
            completeArrayMemberReference(isStatic, result);
        } else if (type instanceof TypeVariable) {
            completeTypeVariableMemberReference(task, scope, (TypeVariable) type, isStatic, partial, result);
        } else if (type instanceof DeclaredType) {
            completeDeclaredTypeMemberReference(task, scope, (DeclaredType) type, isStatic, partial, result);
        }
    }

    private void completeArrayMemberReference(boolean isStatic, CompletionResult result) {
        if (!isStatic) {
            result.add(keyword("new"));
        }
    }

    private void completeTypeVariableMemberReference(
            CompileTask task, Scope scope, TypeVariable type,
            boolean isStatic, String partial, CompletionResult result) {
        if (token.isCancellationRequested) {
            return;
        }
        if (type.getUpperBound() instanceof DeclaredType) {
            completeDeclaredTypeMemberReference(
                    task, scope, (DeclaredType) type.getUpperBound(), isStatic, partial, result);
        } else if (type.getUpperBound() instanceof TypeVariable) {
            completeTypeVariableMemberReference(
                    task, scope, (TypeVariable) type.getUpperBound(), isStatic, partial, result);
        }
    }

    private void completeDeclaredTypeMemberReference(
            CompileTask task, Scope scope, DeclaredType type,
            boolean isStatic, String partial, CompletionResult result) {
        if (token.isCancellationRequested) {
            return;
        }
        Trees trees = Trees.instance(task.task);
        TypeElement typeElement = (TypeElement) type.asElement();
        for (Element member : task.task.getElements().getAllMembers(typeElement)) {
            if (!StringSearch.matchesPartialName(member.getSimpleName(), partial)) continue;
            if (member.getKind() != ElementKind.METHOD) continue;
            if (!trees.isAccessible(scope, member, type)) continue;
            if (!isStatic && member.getModifiers().contains(Modifier.STATIC)) continue;
            if (member.getKind() == ElementKind.METHOD) {
                result.add(method((ExecutableElement) member, false));
            } else {
                result.add(item(task, member));
            }
        }
        if (isStatic) {
            result.add(keyword("new"));
        }
    }
}
