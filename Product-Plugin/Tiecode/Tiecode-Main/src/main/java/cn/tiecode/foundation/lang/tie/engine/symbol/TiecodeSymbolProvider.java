package cn.tiecode.foundation.lang.tie.engine.symbol;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.symbol.DocumentSymbol;
import com.rapid.api.lang.engine.symbol.SymbolInfo;
import com.rapid.api.lang.engine.symbol.SymbolProvider;
import com.rapid.framework.vfs.VirtualFile;

import java.util.Collections;
import java.util.List;

import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.compiler.ide.TCSourceElementsResult;
import cn.tiecode.compiler.ide.TCWorkspaceElementsResult;
import cn.tiecode.foundation.lang.tie.TCConvertUtil;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageContext;
import cn.tiecode.foundation.lang.tie.engine.TiecodeProvider;

public class TiecodeSymbolProvider extends TiecodeProvider implements SymbolProvider {
    public TiecodeSymbolProvider(TiecodeLanguageContext context) {
        super(context);
    }

    @Override
    public List<DocumentSymbol> documentSymbols(VirtualFile virtualFile, CancellationToken token) {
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
            TCSourceElementsResult result = ideService.sourceElements(virtualFile.asURI());
            if (token != null && token.isCancellationRequested) {
                return Collections.emptyList();
            }
            return TCConvertUtil.convertAsRapidDocumentSymbols(result);
        } catch (Throwable ignore) {
            return Collections.emptyList();
        } finally {
            subscription.dispose();
        }
    }

    @Override
    public List<SymbolInfo> workspaceSymbols(String keyword, CancellationToken token) {
        if (context == null) {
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
            TCWorkspaceElementsResult result = ideService.workspaceElements(keyword == null ? "" : keyword);
            if (token != null && token.isCancellationRequested) {
                return Collections.emptyList();
            }
            return TCConvertUtil.convertAsRapidSymbolInfos(result);
        } catch (Throwable ignore) {
            return Collections.emptyList();
        } finally {
            subscription.dispose();
        }
    }
}
