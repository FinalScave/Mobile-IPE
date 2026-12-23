package studio.java.base.lang.java.engine.action;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.action.CodeAction;
import com.rapid.api.lang.engine.action.CodeActionContext;
import com.rapid.api.lang.engine.action.CodeActionProvider;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.framework.vfs.local.LocalVirtualFile;
import com.rapid.util.collection.CollectionUtils;

import java.util.List;

import studio.java.base.lang.java.compiler.JavaCompilerService;
import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;

public class JavaCodeActionProvider extends JavaProvider implements CodeActionProvider {
    public JavaCodeActionProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public List<CodeAction> codeActions(DocumentRange documentRange, CodeActionContext actionContext, CancellationToken token) {
        if (!isLocalFile(documentRange.virtualFile)) {
            return null;
        }
        JavaCompilerService compiler = context.compiler();
        QuickfixCodeActionMaker quickfixCodeActionEngine = new QuickfixCodeActionMaker(compiler);
        InstantCodeActionMaker instantCodeActionEngine = new InstantCodeActionMaker(compiler);
        List<CodeAction> quickfixActions = quickfixCodeActionEngine.codeActions(documentRange, actionContext);
        List<CodeAction> instantActions = instantCodeActionEngine.codeActions(documentRange);
        return CollectionUtils.combineLists(quickfixActions, instantActions);
    }
}
