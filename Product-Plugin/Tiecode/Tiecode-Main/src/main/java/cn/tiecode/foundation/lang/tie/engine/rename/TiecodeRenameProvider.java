package cn.tiecode.foundation.lang.tie.engine.rename;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.api.lang.engine.baseModel.WorkspaceEdit;
import com.rapid.api.lang.engine.rename.RenameDetail;
import com.rapid.api.lang.engine.rename.RenameProvider;

import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.compiler.ide.TCCursorParams;
import cn.tiecode.compiler.ide.TCRenameResult;
import cn.tiecode.compiler.ide.TCRenameSymbolInfo;
import cn.tiecode.foundation.lang.tie.TCConvertUtil;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageContext;
import cn.tiecode.foundation.lang.tie.engine.TiecodeProvider;

/**
 * 重命名
 * @author Scave
 */
public class TiecodeRenameProvider extends TiecodeProvider implements RenameProvider {

    public TiecodeRenameProvider(TiecodeLanguageContext languageContext) {
        super(languageContext);
    }

    @Override
    public RenameDetail prepareRename(DocumentPosition documentPosition, CancellationToken token) {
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
            TCCursorParams tcCursorParams = TCConvertUtil.convertAsTCCursorParams(documentPosition);
            TCRenameSymbolInfo renameSymbolInfo = ideService.prepareRename(tcCursorParams);
            if (token != null && token.isCancellationRequested) {
                return null;
            }
            if (renameSymbolInfo == null) {
                return null;
            }
            return TCConvertUtil.convertAsRapidRenameDetail(renameSymbolInfo);
        } catch (Throwable ignore) {
            return null;
        } finally {
            subscription.dispose();
        }
    }

    @Override
    public boolean isValidName(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        return Character.isJavaIdentifierPart(text.charAt(0));
    }

    @Override
    public WorkspaceEdit rename(DocumentRange documentRange, String newName, CancellationToken token) {
        if (context == null || documentRange == null || documentRange.virtualFile == null || newName == null) {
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
            TCCursorParams tcCursorParams = TCConvertUtil.convertAsTCCursorParams(documentRange);
            TCRenameResult tcRenameResult = ideService.rename(tcCursorParams, newName);
            if (token != null && token.isCancellationRequested) {
                return null;
            }
            if (tcRenameResult == null) {
                return null;
            }
            return TCConvertUtil.convertAsRapidWorkspaceEdit(tcRenameResult.projectEdit);
        } catch (Throwable ignore) {
            return null;
        } finally {
            subscription.dispose();
        }
    }
}
