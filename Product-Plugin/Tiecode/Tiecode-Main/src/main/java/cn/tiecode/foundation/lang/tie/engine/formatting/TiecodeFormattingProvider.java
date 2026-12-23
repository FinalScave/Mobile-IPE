package cn.tiecode.foundation.lang.tie.engine.formatting;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.api.lang.engine.baseModel.TextEdit;
import com.rapid.api.lang.engine.formatting.FormattingProvider;

import java.util.Collections;
import java.util.List;

import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.compiler.ide.TCFormattingResult;
import cn.tiecode.foundation.lang.tie.TCConvertUtil;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageContext;
import cn.tiecode.foundation.lang.tie.engine.TiecodeProvider;

public class TiecodeFormattingProvider extends TiecodeProvider implements FormattingProvider {
    public TiecodeFormattingProvider(TiecodeLanguageContext context) {
        super(context);
    }

    @Override
    public boolean shouldFormat(String changedText) {
        return changedText != null && changedText.contains("\n");
    }

    @Override
    public List<TextEdit> formatting(DocumentRange documentRange, CancellationToken token) {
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
            TCFormattingResult result = ideService.format(documentRange.virtualFile.asURI());
            if (token != null && token.isCancellationRequested) {
                return Collections.emptyList();
            }
            return TCConvertUtil.convertAsRapidTextEdits(result);
        } catch (Throwable ignore) {
            return Collections.emptyList();
        } finally {
            subscription.dispose();
        }
    }
}
