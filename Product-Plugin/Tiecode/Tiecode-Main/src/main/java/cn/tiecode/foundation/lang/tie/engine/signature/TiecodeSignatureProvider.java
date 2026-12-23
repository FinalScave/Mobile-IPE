package cn.tiecode.foundation.lang.tie.engine.signature;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.signature.SignatureHelp;
import com.rapid.api.lang.engine.signature.SignatureProvider;

import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.compiler.ide.TCCursorParams;
import cn.tiecode.compiler.ide.TCSignatureHelpParams;
import cn.tiecode.compiler.ide.TCSignatureHelpResult;
import cn.tiecode.foundation.lang.tie.TCConvertUtil;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageContext;
import cn.tiecode.foundation.lang.tie.engine.TiecodeProvider;

/**
 * 方法签名信息工具
 * @author Scave
 */
public class TiecodeSignatureProvider extends TiecodeProvider implements SignatureProvider {
    public TiecodeSignatureProvider(TiecodeLanguageContext languageContext) {
        super(languageContext);
    }

    @Override
    public boolean shouldTrigger(String insertedText) {
        if (insertedText == null) {
            return false;
        }
        return ",".equals(insertedText) || insertedText.endsWith("($0)");
    }

    @Override
    public SignatureHelp signatureHelp(DocumentPosition documentPosition, CancellationToken token) {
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
            TCSignatureHelpParams tcSignatureHelpParams = new TCSignatureHelpParams();
            tcSignatureHelpParams.uri = documentPosition.virtualFile.asURI();
            tcSignatureHelpParams.position = TCConvertUtil.convertAsTCPosition(documentPosition.position);
            tcSignatureHelpParams.triggerChar = ',';
            TCSignatureHelpResult tcSignatureHelpResult = ideService.signatureHelp(tcSignatureHelpParams);
            if (token != null && token.isCancellationRequested) {
                return null;
            }
            if (tcSignatureHelpResult == null) {
                return null;
            }
            return TCConvertUtil.convertAsSignatureHelp(tcSignatureHelpResult);
        } catch (Throwable ignore) {
            return null;
        } finally {
            subscription.dispose();
        }
    }
}
