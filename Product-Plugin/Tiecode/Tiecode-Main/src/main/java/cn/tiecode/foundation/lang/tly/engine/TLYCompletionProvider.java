package cn.tiecode.foundation.lang.tly.engine;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.completion.CompletionItem;
import com.rapid.api.lang.engine.completion.CompletionParams;
import com.rapid.api.lang.engine.completion.CompletionProvider;
import com.rapid.api.lang.engine.completion.CompletionResult;

import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.compiler.ide.TCCompletionParams;
import cn.tiecode.compiler.ide.TCCompletionResult;
import cn.tiecode.foundation.lang.tie.TCConvertUtil;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageContext;
import cn.tiecode.foundation.lang.tie.engine.TiecodeProvider;

public class TLYCompletionProvider extends TiecodeProvider implements CompletionProvider {
    public TLYCompletionProvider(TiecodeLanguageContext languageContext) {
        super(languageContext);
    }

    @Override
    public void complete(CompletionParams params, CompletionResult result, CancellationToken token) {
        if (context == null || params == null || result == null || params.content == null) {
            return;
        }
        TCIDEService ideService = context.getIDEService();
        if (ideService == null) {
            return;
        }
        if (token != null && token.isCancellationRequested) {
            return;
        }
        CancellationToken.Subscription subscription = bindNativeCancel(token, ideService);
        try {
            if (token != null && token.isCancellationRequested) {
                return;
            }
            TCCompletionParams tcParams = TCConvertUtil.convertAsTCCompletionParams(params);
            TCCompletionResult tcResult = ideService.completeTLY(params.content, tcParams);
            if (tcResult == null || (token != null && token.isCancellationRequested)) {
                return;
            }
            TCConvertUtil.convertIntoRapidCompletionResult(tcResult, result);
        } catch (Throwable ignore) {
        } finally {
            subscription.dispose();
        }
    }

    @Override
    public void resolve(CompletionItem item) {
    }
}
