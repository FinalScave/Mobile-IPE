package studio.java.base.lang.java.engine.refactor;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.action.CodeAction;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.api.lang.engine.refactor.RefactorProvider;

import java.util.List;

import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;

public class JavaRefactorProvider extends JavaProvider implements RefactorProvider {
    public JavaRefactorProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public List<CodeAction> codeActions(DocumentRange documentRange, CancellationToken actionContext) {
        RefactorCodeActionMaker engine = new RefactorCodeActionMaker(context.compiler());
        List<CodeAction> actions = engine.codeActions(documentRange);
        return actions;
    }
}
