package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.compiler.ParseTask;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;
import studio.java.base.lang.java.util.find.FindTypeDeclarationAt;
import studio.java.base.lang.java.engine.rewrite.util.EditHelper;

import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.type.DeclaredType;
import org.openjdk.javax.lang.model.type.ExecutableType;
import org.openjdk.javax.lang.model.util.Types;
import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.tree.Tree;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.util.Collections;
import java.util.Map;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

public class OverrideInheritedMethod implements WorkspaceRewrite {
    final TypeElement superClass;
    final ExecutableElement superMethod;
    final File file;
    final int cursor;

    public OverrideInheritedMethod(TypeElement superClass, ExecutableElement superMethod, File file, int cursor) {
        this.superClass = superClass;
        this.superMethod = superMethod;
        this.file = file;
        this.cursor = cursor;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        Position insertPoint = insertNearCursor(compiler);
        String insertText = insertText(compiler);
        TextEdit[] edits = {new TextEdit(new Range(insertPoint, insertPoint), insertText)};
        return Collections.singletonMap(file, edits);
    }

    private String insertText(CompilerService compiler) {
        try (CompileTask task = compiler.compile(file)) {
            Types types = task.task.getTypes();
            Trees trees = Trees.instance(task.task);
            ClassTree thisTree = new FindTypeDeclarationAt(task.task).scan(task.root(), (long) cursor);
            TreePath thisPath = trees.getPath(task.root(), thisTree);
            TypeElement thisClass = (TypeElement) trees.getElement(thisPath);
            ExecutableType parameterizedType = (ExecutableType) types.asMemberOf((DeclaredType) thisClass.asType(), superMethod);
            int indent = EditHelper.indent(task.task, task.root(), thisTree) + 4;
            String text = EditHelper.printMethod(superMethod, parameterizedType);
            String replacement = "\n";
            for (int i = 0; i < indent; i++) {
                replacement += " ";
            }
            text = text.replaceAll("\n", replacement);
            text = text + "\n\n";
            return text;
        }
    }

    private Position insertNearCursor(CompilerService compiler) {
        ParseTask task = compiler.parse(file);
        ClassTree parent = new FindTypeDeclarationAt(task.task).scan(task.root, (long) cursor);
        Position next = nextMember(task, parent);
        if (next != Position.NONE) {
            return next;
        }
        return EditHelper.insertAtEndOfClass(task.task, task.root, parent);
    }

    private Position nextMember(ParseTask task, ClassTree parent) {
        SourcePositions pos = Trees.instance(task.task).getSourcePositions();
        for (Tree member : parent.getMembers()) {
            long start = pos.getStartPosition(task.root, member);
            if (start > cursor) {
                int line = (int) task.root.getLineMap().getLineNumber(start);
                return new Position(line - 1, 0);
            }
        }
        return Position.NONE;
    }
}
