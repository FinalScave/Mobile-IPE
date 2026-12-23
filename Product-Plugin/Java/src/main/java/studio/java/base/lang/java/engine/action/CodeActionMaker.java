package studio.java.base.lang.java.engine.action;

import com.rapid.api.lang.engine.action.CodeAction;
import com.rapid.api.lang.engine.baseModel.TextEdit;
import com.rapid.api.lang.engine.baseModel.WorkspaceEdit;
import com.rapid.framework.vfs.local.LocalVirtualFile;

import studio.java.base.lang.java.compiler.CompilerService;
import studio.java.base.lang.java.engine.rewrite.SingleRewrite;
import studio.java.base.lang.java.engine.rewrite.WorkspaceRewrite;

import java.io.File;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public abstract class CodeActionMaker {
    protected CompilerService compiler;

    public CodeActionMaker(CompilerService compiler) {
        this.compiler = compiler;
    }

    protected CodeAction createAction(String title, File file, SingleRewrite rewrite) {
        TextEdit textEdit = rewrite.rewrite(compiler);
        CodeAction action = new CodeAction();
        action.title = title;
        WorkspaceEdit workspaceEdit = new WorkspaceEdit();
        workspaceEdit.changes = Collections.singletonMap(new LocalVirtualFile(file), Collections.singletonList(textEdit));
        action.workspaceEdit = workspaceEdit;
        return action;
    }

    protected CodeAction createAction(String title, WorkspaceRewrite rewrite) {
        Map<File, TextEdit[]> edits = rewrite.rewrite(compiler);
        if (edits == WorkspaceRewrite.CANCELLED) {
            return null;
        }
        CodeAction action = new CodeAction();
        action.title = title;
        action.workspaceEdit = new WorkspaceEdit();
        for (File file : edits.keySet()) {
            List<TextEdit> editList = new LinkedList<>();
            Collections.addAll(editList, edits.get(file));
            action.workspaceEdit.changes.put(new LocalVirtualFile(file), editList);
        }
        return action;
    }
}
