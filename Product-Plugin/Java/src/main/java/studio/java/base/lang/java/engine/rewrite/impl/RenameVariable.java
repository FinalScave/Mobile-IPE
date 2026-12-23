package studio.java.base.lang.java.engine.rewrite.impl;

import studio.java.base.lang.java.compiler.CompileTask;
import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;
import studio.java.base.lang.java.engine.rewrite.util.FindVariableAt;
import studio.java.base.lang.java.engine.rewrite.util.RenameHelper;

import org.openjdk.source.tree.CompilationUnitTree;
import org.openjdk.source.tree.VariableTree;
import org.openjdk.source.util.TreePath;
import org.openjdk.source.util.Trees;

import java.io.File;
import java.util.Collections;
import java.util.Map;

import com.rapid.api.lang.engine.baseModel.TextEdit;

public class RenameVariable implements WorkspaceRewrite {
    final File file;
    final int position;
    final String newName;

    public RenameVariable(File file, int position, String newName) {
        this.file = file;
        this.position = position;
        this.newName = newName;
    }

    @Override
    public Map<File, TextEdit[]> rewrite(CompilerService compiler) {
        try (CompileTask compile = compiler.compile(file)) {
            Trees trees = Trees.instance(compile.task);
            CompilationUnitTree root = compile.root();
            VariableTree found = new FindVariableAt(compile.task).scan(root, position);
            if (found == null) {
                return CANCELLED;
            }
            TreePath rename = trees.getPath(root, found);
            TextEdit[] edits = new RenameHelper(compile).renameVariable(root, rename, newName);
            return Collections.singletonMap(file, edits);
        }
    }
}
