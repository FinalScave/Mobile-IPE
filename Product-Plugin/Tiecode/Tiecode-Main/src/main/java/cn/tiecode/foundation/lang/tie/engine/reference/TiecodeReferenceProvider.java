package cn.tiecode.foundation.lang.tie.engine.reference;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.reference.ReferenceProvider;
import com.rapid.framework.data.document.Location;

import java.util.Collections;
import java.util.List;

import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.compiler.ide.TCReferenceResult;
import cn.tiecode.foundation.lang.tie.TCConvertUtil;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageContext;
import cn.tiecode.foundation.lang.tie.engine.TiecodeProvider;

public class TiecodeReferenceProvider extends TiecodeProvider implements ReferenceProvider {
    public TiecodeReferenceProvider(TiecodeLanguageContext context) {
        super(context);
    }

    @Override
    public List<Location> findReferences(DocumentPosition documentPosition, CancellationToken token) {
        if (context == null || documentPosition == null || documentPosition.virtualFile == null) {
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
            TCReferenceResult result = ideService.findReferences(
                    TCConvertUtil.convertAsTCCursorParams(documentPosition));
            if (token != null && token.isCancellationRequested) {
                return Collections.emptyList();
            }
            return TCConvertUtil.convertAsRapidLocations(result);
        } catch (Throwable ignore) {
            return Collections.emptyList();
        } finally {
            subscription.dispose();
        }
    }
}
