package cn.tiecode.foundation.lang.tie.engine.lint;

import com.rapid.api.lang.engine.CancellationToken;
import com.rapid.api.lang.engine.lint.Diagnostic;
import com.rapid.api.lang.engine.lint.LintProvider;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.util.collection.CollectionUtils;

import java.util.Collections;
import java.util.List;

import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.compiler.ide.TCLintResult;
import cn.tiecode.foundation.lang.tie.TCConvertUtil;
import cn.tiecode.foundation.lang.tie.engine.TiecodeLanguageContext;
import cn.tiecode.foundation.lang.tie.engine.TiecodeProvider;

public class TiecodeLintProvider extends TiecodeProvider implements LintProvider {
    public TiecodeLintProvider(TiecodeLanguageContext context) {
        super(context);
    }

    @Override
    public List<Diagnostic> lint(VirtualFile virtualFile, CancellationToken token) {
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
            TCLintResult tcLintResult = ideService.lintFile(virtualFile.asURI());
            if (token != null && token.isCancellationRequested) {
                return Collections.emptyList();
            }
            if (tcLintResult == null || tcLintResult.diagnostics == null) {
                return Collections.emptyList();
            }
            return CollectionUtils.convert(tcLintResult.diagnostics, TCConvertUtil::convertAsRapidDiagnostic);
        } catch (Throwable ignore) {
            return Collections.emptyList();
        } finally {
            subscription.dispose();
        }
    }
}
