package cn.tiecode.foundation.lang.tie.engine.hover;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.hover.Hover;
import com.rapid.api.lang.engine.hover.HoverProvider;

import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.compiler.ide.TCMarkupContent;
import cn.tiecode.foundation.lang.tie.TCConvertUtil;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageContext;
import cn.tiecode.foundation.lang.tie.engine.TiecodeProvider;

/**
 * 鼠标悬停显示语法树成员详细信息Provider
 *
 * @author Scave
 */
public class TiecodeHoverProvider extends TiecodeProvider implements HoverProvider {

    public TiecodeHoverProvider(TiecodeLanguageContext languageContext) {
        super(languageContext);
    }

    @Override
    public Hover hover(DocumentPosition documentPosition, CancellationToken token) {
        if (context == null || documentPosition == null || documentPosition.virtualFile == null) {
            return null;
        }
        TCIDEService ideService = context.getIDEService();
        if (ideService == null) {
            return null;
        }
        if (token != null && token.isCancellationRequested) {
            return null;
        }
        CancellationToken.Subscription subscription = bindNativeCancel(token, ideService);
        try {
            if (token != null && token.isCancellationRequested) {
                return null;
            }
            TCMarkupContent tcMarkupContent = ideService.hover(TCConvertUtil.convertAsTCCursorParams(documentPosition));
            if (token != null && token.isCancellationRequested) {
                return null;
            }
            if (tcMarkupContent == null) {
                return null;
            }
            return TCConvertUtil.convertAsRapidHover(tcMarkupContent);
        } catch (Throwable ignore) {
            return null;
        } finally {
            subscription.dispose();
        }
    }
}
