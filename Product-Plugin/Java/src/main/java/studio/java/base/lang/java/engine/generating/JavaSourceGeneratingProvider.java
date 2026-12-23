package studio.java.base.lang.java.engine.generating;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.action.CodeAction;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.api.lang.engine.source.SourceGeneratingProvider;

import java.util.List;

import studio.java.base.lang.java.engine.JavaLanguageContext;
import studio.java.base.lang.java.engine.JavaProvider;

public class JavaSourceGeneratingProvider extends JavaProvider implements SourceGeneratingProvider {
    public JavaSourceGeneratingProvider(JavaLanguageContext context) {
        super(context);
    }

    @Override
    public List<CodeAction> codeActions(DocumentRange documentRange, CancellationToken actionContext) {
        SourceCodeActionMaker engine = new SourceCodeActionMaker(context.compiler());
        List<CodeAction> actions = engine.codeActions(documentRange);
        return actions;
    }
}
