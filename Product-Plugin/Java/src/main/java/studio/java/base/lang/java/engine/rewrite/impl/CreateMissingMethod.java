package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;
import studio.java.base.lang.java.engine.rewrite.util.EditHelper;
import studio.java.base.lang.java.engine.rewrite.util.FindMethodCallAt;

import com.rapid.util.text.StringJoiner;

import org.openjdk.javax.lang.model.element.Name;
import org.openjdk.javax.lang.model.type.DeclaredType;
import org.openjdk.javax.lang.model.type.TypeMirror;
import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.ExpressionTree;
import org.openjdk.source.tree.IdentifierTree;
import org.openjdk.source.tree.MemberReferenceTree;
import org.openjdk.source.tree.MemberSelectTree;
import org.openjdk.source.tree.MethodInvocationTree;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.util.Collections;
import java.util.Map;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

public class CreateMissingMethod implements WorkspaceRewrite {
    final File file;
    final int position;

    public CreateMissingMethod(File file, int position) {
        this.file = file;
        this.position = position;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        try (CompileTask task = compiler.compile(file)) {
            Trees trees = Trees.instance(task.task);
            MethodInvocationTree call = new FindMethodCallAt(task.task).scan(task.root(), position);
            if (call == null) return CANCELLED;
            TreePath path = trees.getPath(task.root(), call);
            String insertText = "\n" + printMethodHeader(task, call) + " {\n    // TODO\n}";
            ClassTree surroundingClass = surroundingClass(path);
            int indent = EditHelper.indent(task.task, task.root(), surroundingClass) + 4;
            StringBuilder replacement = new StringBuilder("\n");
            for (int i = 0; i < indent; i++) {
                replacement.append(" ");
            }
            insertText = insertText.replaceAll("\n", replacement.toString());
            insertText = insertText + "\n";
            Position insertPoint = EditHelper.insertAfter(task.task, task.root(), surroundingMethod(path));
            TextEdit[] edits = {new TextEdit(new Range(insertPoint, insertPoint), insertText)};
            return Collections.singletonMap(file, edits);
        }
    }

    private ClassTree surroundingClass(TreePath call) {
        while (call != null) {
            if (call.getLeaf() instanceof ClassTree) {
                return (ClassTree) call.getLeaf();
            }
            call = call.getParentPath();
        }
        throw new RuntimeException("No surrounding class");
    }

    private MethodTree surroundingMethod(TreePath call) {
        while (call != null) {
            if (call.getLeaf() instanceof MethodTree) {
                return (MethodTree) call.getLeaf();
            }
            call = call.getParentPath();
        }
        throw new RuntimeException("No surrounding class");
    }

    private String printMethodHeader(CompileTask task, MethodInvocationTree call) {
        String methodName = extractMethodName(call.getMethodSelect());
        String returnType = "void"; // TODO infer type
        if (returnType.equals(methodName)) {
            returnType = "_";
        }
        String parameters = printParameters(task, call);
        return "private " + returnType + " " + methodName + "(" + parameters + ")";
    }

    private String printParameters(CompileTask task, MethodInvocationTree call) {
        Trees trees = Trees.instance(task.task);
        StringJoiner join = new StringJoiner(", ");
        for (int i = 0; i < call.getArguments().size(); i++) {
            TypeMirror type = trees.getTypeMirror(trees.getPath(task.root(), call.getArguments().get(i)));
            String name = guessParameterName(call.getArguments().get(i), type);
            String printType = EditHelper.printType(type);
            join.add(printType + " " + name);
        }
        return join.toString();
    }

    private String extractMethodName(ExpressionTree method) {
        if (method instanceof IdentifierTree) {
            IdentifierTree id = (IdentifierTree) method;
            return id.getName().toString();
        } else if (method instanceof MemberSelectTree) {
            MemberSelectTree select = (MemberSelectTree) method;
            return select.getIdentifier().toString();
        } else {
            return "_";
        }
    }

    private String guessParameterName(Tree argument, TypeMirror type) {
        String fromTree = guessParameterNameFromTree(argument);
        if (!fromTree.isEmpty()) {
            return fromTree;
        }
        String fromType = guessParameterNameFromType(type);
        if (!fromType.isEmpty()) {
            return fromType;
        }
        return "_";
    }

    private String guessParameterNameFromTree(Tree argument) {
        if (argument instanceof IdentifierTree) {
            IdentifierTree id = (IdentifierTree) argument;
            return id.getName().toString();
        } else if (argument instanceof MemberSelectTree) {
            MemberSelectTree select = (MemberSelectTree) argument;
            return select.getIdentifier().toString();
        } else if (argument instanceof MemberReferenceTree) {
            MemberReferenceTree reference = (MemberReferenceTree) argument;
            return reference.getName().toString();
        } else {
            return "";
        }
    }

    private String guessParameterNameFromType(TypeMirror type) {
        if (type instanceof DeclaredType) {
            DeclaredType declared = (DeclaredType) type;
            Name name = declared.asElement().getSimpleName();
            return "" + Character.toLowerCase(name.charAt(0)) + name.subSequence(1, name.length());
        } else {
            return "";
        }
    }
}
