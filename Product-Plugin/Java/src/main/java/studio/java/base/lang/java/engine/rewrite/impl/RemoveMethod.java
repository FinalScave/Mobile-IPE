package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.util.find.FindHelper;
import studio.java.base.lang.java.engine.rewrite.util.EditHelper;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;

import org.openjdk.javax.lang.model.element.ExecutableElement;
import org.openjdk.source.tree.MethodTree;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.util.Collections;
import java.util.Map;

import com.rapid.api.lang.engine.baseModel.TextEdit;

public class RemoveMethod implements WorkspaceRewrite {
    final String className, methodName;
    final String[] erasedParameterTypes;

    public RemoveMethod(String className, String methodName, String[] erasedParameterTypes) {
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
            ExecutableElement methodElement = FindHelper.findMethod(task, className, methodName, erasedParameterTypes);
            MethodTree methodTree = Trees.instance(task.task).getTree(methodElement);
            TextEdit[] edits = {new EditHelper(task.task).removeTree(task.root(), methodTree)};
            return Collections.singletonMap(file, edits);
        }
    }
}
