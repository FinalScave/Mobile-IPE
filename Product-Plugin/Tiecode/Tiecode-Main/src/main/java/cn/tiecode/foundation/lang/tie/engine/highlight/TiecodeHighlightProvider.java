package cn.tiecode.foundation.lang.tie.engine.highlight;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.highlight.DocumentHighlight;
import com.rapid.api.lang.engine.highlight.HighlightProvider;
import com.rapid.framework.vfs.VirtualFile;

import java.util.Collections;
import java.util.List;

import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.compiler.ide.TCHighlightResult;
import cn.tiecode.foundation.lang.tie.TCConvertUtil;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageContext;
import cn.tiecode.foundation.lang.tie.engine.TiecodeProvider;

public class TiecodeHighlightProvider extends TiecodeProvider implements HighlightProvider {
    public TiecodeHighlightProvider(TiecodeLanguageContext context) {
        super(context);
    }

    @Override
    public List<DocumentHighlight> documentHighlights(VirtualFile virtualFile, CancellationToken token) {
        if (context == null || virtualFile == null) {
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
            TCHighlightResult result = ideService.highlight(virtualFile.asURI());
            if (token != null && token.isCancellationRequested) {
                return Collections.emptyList();
            }
            return TCConvertUtil.convertAsRapidHighlights(result);
        } catch (Throwable ignore) {
            return Collections.emptyList();
        } finally {
            subscription.dispose();
        }
    }
}
