package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.util.find.FindHelper;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;

import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.source.tree.LineMap;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.util.SourcePositions;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.util.Collections;
import java.util.Map;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.api.lang.engine.baseModel.TextEdit;

public class AddSuppressWarningAnnotation implements WorkspaceRewrite {
    final String className, methodName;
    final String[] erasedParameterTypes;

    public AddSuppressWarningAnnotation(String className, String methodName, String[] erasedParameterTypes) {
        this.className = className;
        this.methodName = methodName;
        this.erasedParameterTypes = erasedParameterTypes;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        File file = compiler.findTypeDeclaration(className);
        if (file == CompilerService.NOT_FOUND) {
            return CANCELLED;
        }
        try (CompileTask task = compiler.compile(file)) {
            Trees trees = Trees.instance(task.task);
            ExecutableElement methodElement = FindHelper.findMethod(task, className, methodName, erasedParameterTypes);
            MethodTree methodTree = trees.getTree(methodElement);
            SourcePositions pos = trees.getSourcePositions();
            int startMethod = (int) pos.getStartPosition(task.root(), methodTree);
            LineMap lines = task.root().getLineMap();
            int line = (int) lines.getLineNumber(startMethod);
            int column = (int) lines.getColumnNumber(startMethod);
            int startLine = (int) lines.getStartPosition(line);
            StringBuilder indent = new StringBuilder();
            for (int i = 0; i < startMethod - startLine; i++) {
                indent.append(" ");
            }
            String insertText = "@SuppressWarnings(\"unchecked\")\n" + indent;
            Position insertPoint = new Position(line - 1, column - 1);
            TextEdit insert = new TextEdit(new Range(insertPoint, insertPoint), insertText);
            TextEdit[] edits = {insert};
            return Collections.singletonMap(file, edits);
        }
    }
}
