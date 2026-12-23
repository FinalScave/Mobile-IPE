package cn.tiecode.foundation.lang.tie.engine.action;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.action.CodeAction;
import com.rapid.api.lang.engine.action.CodeActionContext;
import com.rapid.api.lang.engine.action.CodeActionProvider;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.api.lang.engine.source.SourceGeneratingProvider;

import java.util.Collections;
import java.util.List;

import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.compiler.ide.TCCodeActionResult;
import cn.tiecode.foundation.lang.tie.TCConvertUtil;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageContext;
import cn.tiecode.foundation.lang.tie.engine.TiecodeProvider;

public class TiecodeCodeActionProvider extends TiecodeProvider
        implements CodeActionProvider, SourceGeneratingProvider {
    public TiecodeCodeActionProvider(TiecodeLanguageContext context) {
        super(context);
    }

    @Override
    public List<CodeAction> codeActions(
            DocumentRange documentRange,
            CodeActionContext actionContext,
            CancellationToken token
    ) {
        return Collections.emptyList();
    }

    @Override
    public List<CodeAction> codeActions(DocumentRange documentRange, CancellationToken token) {
        if (context == null || documentRange == null || documentRange.virtualFile == null) {
            return Collections.emptyList();
        }
        TCIDEService ideService = context.getIDEService();
        if (ideService == null) {
            return Collections.emptyList();
        }
        if (token != null && token.isCancellationRequested) {
            return Collections.emptyList();
        }
        CancellationToken.Subscription subscription = bindNativeCancel(token, ideService);
        try {
            if (token != null && token.isCancellationRequested) {
                return Collections.emptyList();
            }
            TCCodeActionResult result = ideService.generateEvent(
                    TCConvertUtil.convertAsTCCursorParams(documentRange));
            if (token != null && token.isCancellationRequested) {
                return Collections.emptyList();
            }
            return TCConvertUtil.convertAsRapidCodeActions(result, documentRange.virtualFile);
        } catch (Throwable ignore) {
            return Collections.emptyList();
        } finally {
            subscription.dispose();
        }
    }
}
