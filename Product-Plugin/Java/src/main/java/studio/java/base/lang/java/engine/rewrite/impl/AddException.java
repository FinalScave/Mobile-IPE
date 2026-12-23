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

public class AddException implements WorkspaceRewrite {
    final String className, methodName;
    final String[] erasedParameterTypes;
    final String exceptionType;

    public AddException(String className, String methodName, String[] erasedParameterTypes, String exceptionType) {
        this.className = className;
        this.methodName = methodName;
        this.erasedParameterTypes = erasedParameterTypes;
        this.exceptionType = exceptionType;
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
            LineMap lines = task.root().getLineMap();
            long startBody = pos.getStartPosition(task.root(), methodTree.getBody());
            int line = (int) lines.getLineNumber(startBody);
            int column = (int) lines.getColumnNumber(startBody);
            Position insertPos = new Position(line - 1, column - 1);
            String packageName = "";
            String simpleName = exceptionType;
            int lastDot = simpleName.lastIndexOf('.');
            if (lastDot != -1) {
                packageName = exceptionType.substring(0, lastDot);
                simpleName = exceptionType.substring(lastDot + 1);
            }
            String insertText;
            if (methodTree.getThrows().isEmpty()) {
                insertText = "throws " + simpleName + " ";
            } else {
                insertText = ", " + simpleName + " ";
            }
            TextEdit insertThrows = new TextEdit(new Range(insertPos, insertPos), insertText);
            TextEdit[] edits = {insertThrows};
            return Collections.singletonMap(file, edits);
        }
    }
}
