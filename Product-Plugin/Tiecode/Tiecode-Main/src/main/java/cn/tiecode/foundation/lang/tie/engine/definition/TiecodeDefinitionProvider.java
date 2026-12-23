package cn.tiecode.foundation.lang.tie.engine.definition;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.definition.DefinitionProvider;
import com.rapid.framework.data.document.Location;

import java.util.Collections;
import java.util.List;

import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.compiler.ide.TCDefinitionResult;
import cn.tiecode.compiler.ide.TCLocation;
import cn.tiecode.foundation.lang.tie.TCConvertUtil;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageContext;
import cn.tiecode.foundation.lang.tie.engine.TiecodeProvider;

/**
 * 转到定义Provider
 *
 * @author Scave
 */
public class TiecodeDefinitionProvider extends TiecodeProvider implements DefinitionProvider {

    public TiecodeDefinitionProvider(TiecodeLanguageContext languageContext) {
        super(languageContext);
    }

    @Override
    public List<Location> gotoDefinitions(DocumentPosition documentPosition, CancellationToken token) {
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
            TCDefinitionResult definitionResult = ideService.findDefinition(TCConvertUtil.convertAsTCCursorParams(documentPosition));
            if (token != null && token.isCancellationRequested) {
                return Collections.emptyList();
            }
            if (definitionResult == null || definitionResult.location == null) {
                return Collections.emptyList();
            }
            Location location = TCConvertUtil.convertAsRapidLocation(definitionResult.location);
            if (location == null) {
                return Collections.emptyList();
            }
            return Collections.singletonList(location);
        } catch (Throwable ignore) {
            return Collections.emptyList();
        } finally {
            subscription.dispose();
        }
    }
}
