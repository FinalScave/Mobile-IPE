package cn.tiecode.foundation.lang.tie.engine;

import com.rapid.api.lang.engine.DefaultLanguageEngine;
import com.rapid.api.lang.engine.lint.LintProvider;

import cn.tiecode.foundation.lang.tie.engine.action.TiecodeCodeActionProvider;
import cn.tiecode.foundation.lang.tie.engine.completion.TiecodeCompletionProvider;
import cn.tiecode.foundation.lang.tie.engine.definition.TiecodeDefinitionProvider;
import cn.tiecode.foundation.lang.tie.engine.highlight.TiecodeHighlightProvider;
import cn.tiecode.foundation.lang.tie.engine.hover.TiecodeHoverProvider;
import cn.tiecode.foundation.lang.tie.engine.lint.TiecodeLintProvider;
import cn.tiecode.foundation.lang.tie.engine.reference.TiecodeReferenceProvider;
import cn.tiecode.foundation.lang.tie.engine.rename.TiecodeRenameProvider;
import cn.tiecode.foundation.lang.tie.engine.signature.TiecodeSignatureProvider;
import cn.tiecode.foundation.lang.tie.engine.symbol.TiecodeSymbolProvider;

public class TiecodeLanguageEngine extends DefaultLanguageEngine {
    private LintProvider tiecodeLintProvider;

    public TiecodeLanguageEngine() {
        setCompletion(new TiecodeCompletionProvider(getContext()));
        setDefinition(new TiecodeDefinitionProvider(getContext()));
        setHighlight(new TiecodeHighlightProvider(getContext()));
        setHover(new TiecodeHoverProvider(getContext()));
        setReference(new TiecodeReferenceProvider(getContext()));
        setRename(new TiecodeRenameProvider(getContext()));
        setSignatureHelp(new TiecodeSignatureProvider(getContext()));
        setSymbol(new TiecodeSymbolProvider(getContext()));
        TiecodeCodeActionProvider actionProvider = new TiecodeCodeActionProvider(getContext());
        setCodeAction(actionProvider);
        setSourceGenerating(actionProvider);
        tiecodeLintProvider = new TiecodeLintProvider(getContext());
    }

    @Override
    public TiecodeLanguageContext getContext() {
        return TiecodeLanguageContext.getInstance();
    }

    public void setRealTimeLint(boolean useRealTimeLint) {
        if (useRealTimeLint){
            setLint(tiecodeLintProvider);
        }else {
            setLint(null);
        }
    }

    public LintProvider getExternalLintProvider() {
        return tiecodeLintProvider;
    }
}
