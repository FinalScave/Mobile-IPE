package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;
import studio.java.base.lang.java.engine.rewrite.util.EditHelper;

import com.rapid.util.text.StringJoiner;

import org.openjdk.javax.lang.model.element.Element;
import org.openjdk.javax.lang.model.element.ElementKind;
import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.javax.lang.model.element.Modifier;
import org.openjdk.javax.lang.model.element.TypeElement;
import org.openjdk.javax.lang.model.type.DeclaredType;
import org.openjdk.javax.lang.model.type.ExecutableType;
import org.openjdk.javax.lang.model.util.Elements;
import org.openjdk.javax.lang.model.util.Types;
import org.openjdk.source.tree.ClassTree;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.util.Collections;
import java.util.Map;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

public class ImplementAbstractMethods implements WorkspaceRewrite {
    final File file;
    final ClassTree thisTree;

    public ImplementAbstractMethods(File file, ClassTree thisTree) {
        this.file = file;
        this.thisTree = thisTree;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        StringJoiner insertText = new StringJoiner("\n");
        try (CompileTask task = compiler.compile(file)) {
            Elements elements = task.task.getElements();
            Types types = task.task.getTypes();
            Trees trees = Trees.instance(task.task);
            TreePath path = trees.getPath(task.root(), thisTree);
            TypeElement thisClass = (TypeElement) trees.getElement(path);
            DeclaredType thisType = (DeclaredType) thisClass.asType();
            int indent = EditHelper.indent(task.task, task.root(), thisTree) + 4;
            for (Element member : elements.getAllMembers(thisClass)) {
                if (member.getKind() == ElementKind.METHOD && member.getModifiers().contains(Modifier.ABSTRACT)) {
                    ExecutableElement method = (ExecutableElement) member;
                    ExecutableType parameterizedType = (ExecutableType) types.asMemberOf(thisType, method);
                    String text = EditHelper.printMethod(method, parameterizedType);
                    String replacement = "\n";
                    for (int i = 0; i < indent; i++) {
                        replacement += " ";
                    }
                    text = text.replaceAll("\n", replacement);
                    insertText.add(text);
                }
            }
            Position insert = EditHelper.insertAtEndOfClass(task.task, task.root(), thisTree);
            TextEdit[] edits = {new TextEdit(new Range(insert, insert), insertText + "\n")};
            return Collections.singletonMap(file, edits);
        }
    }
}
