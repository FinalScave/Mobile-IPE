package com.rapid.api.lang.engine;

import com.rapid.api.lang.engine.action.CodeActionProvider;
import com.rapid.api.lang.engine.completion.CompletionProvider;
import com.rapid.api.lang.engine.definition.DefinitionProvider;
import com.rapid.api.lang.engine.element.ElementProvider;
import com.rapid.api.lang.engine.folding.FoldingProvider;
import com.rapid.api.lang.engine.formatting.FormattingProvider;
import com.rapid.api.lang.engine.highlight.HighlightProvider;
import com.rapid.api.lang.engine.hover.HoverProvider;
import com.rapid.api.lang.engine.implementation.ImplementationProvider;
import com.rapid.api.lang.engine.lens.CodeLensProvider;
import com.rapid.api.lang.engine.lint.LintProvider;
import com.rapid.api.lang.engine.refactor.RefactorProvider;
import com.rapid.api.lang.engine.reference.ReferenceProvider;
import com.rapid.api.lang.engine.rename.RenameProvider;
import com.rapid.api.lang.engine.signature.SignatureProvider;
import com.rapid.api.lang.engine.source.SourceGeneratingProvider;
import com.rapid.api.lang.engine.symbol.SymbolProvider;

/**
 * 语言服务的引擎集合，代码提示、高亮等引擎都统一收纳在此，此接口优先级高于LanguageServer
 */
public interface LanguageEngine {

    LanguageContext getContext();

    void setCodeAction(CodeActionProvider codeActionProvider);

    CodeActionProvider getCodeAction();

    void setRefactor(RefactorProvider refactorProvider);

    RefactorProvider getRefactor();

    void setSourceGenerating(SourceGeneratingProvider sourceGeneratingProvider);

    SourceGeneratingProvider getSourceGenerating();

    void setCompletion(CompletionProvider completionProvider);

    CompletionProvider getCompletion();

    void setDefinition(DefinitionProvider definitionProvider);

    DefinitionProvider getDefinition();

    void setLint(LintProvider lintProvider);

    LintProvider getLint();

    void setFormatting(FormattingProvider formattingProvider);

    FormattingProvider getFormatting();

    void setHighlight(HighlightProvider highlightProvider);

    HighlightProvider getHighlight();

    void setHover(HoverProvider hoverProvider);

    HoverProvider getHover();

    void setImplementation(ImplementationProvider implementationProvider);

    ImplementationProvider getImplementation();

    void setReference(ReferenceProvider referenceProvider);

    ReferenceProvider getReference();

    void setRename(RenameProvider renameProvider);

    RenameProvider getRename();

    void setSignatureHelp(SignatureProvider signatureProvider);

    SignatureProvider getSignatureHelp();

    void setSymbol(SymbolProvider symbolProvider);

    SymbolProvider getSymbol();

    void setCodeLens(CodeLensProvider codeLensProvider);

    CodeLensProvider getCodeLens();

    void setFolding(FoldingProvider foldingProvider);

    FoldingProvider getFolding();

    void setElement(ElementProvider elementProvider);

    ElementProvider getElement();
}
