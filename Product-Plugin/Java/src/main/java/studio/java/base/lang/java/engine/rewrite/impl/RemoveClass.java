package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.compiler.ParseTask;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;
import studio.java.base.lang.java.engine.rewrite.util.EditHelper;
import studio.java.base.lang.java.util.find.FindTypeDeclarationAt;

import org.openjdk.source.tree.ClassTree;

import java.io.File;
import java.util.Collections;
import java.util.Map;

import com.rapid.api.lang.engine.baseModel.TextEdit;

public class RemoveClass implements WorkspaceRewrite {
    final File file;
    final int position;

    public RemoveClass(File file, int position) {
        this.file = file;
        this.position = position;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        ParseTask task = compiler.parse(file);
        ClassTree type = new FindTypeDeclarationAt(task.task).scan(task.root, (long) position);
        TextEdit[] edits = {new EditHelper(task.task).removeTree(task.root, type)};
        return Collections.singletonMap(file, edits);
    }
}
