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

public class DefaultLanguageEngine implements LanguageEngine {
    private LanguageContext context = new DefaultLanguageContext();
    private CodeActionProvider codeActionProvider;
    private RefactorProvider refactorProvider;
    private SourceGeneratingProvider sourceGeneratingProvider;
    private CompletionProvider completionProvider;
    private DefinitionProvider definitionProvider;
    private ElementProvider elementProvider;
    private FoldingProvider foldingProvider;
    private FormattingProvider formattingProvider;
    private HighlightProvider highlightProvider;
    private HoverProvider hoverProvider;
    private ImplementationProvider implementationProvider;
    private CodeLensProvider codeLensProvider;
    private LintProvider lintProvider;
    private ReferenceProvider referenceProvider;
    private RenameProvider renameProvider;
    private SignatureProvider signatureProvider;
    private SymbolProvider symbolProvider;

    @Override
    public LanguageContext getContext() {
        return context;
    }

    @Override
    public void setCodeAction(CodeActionProvider codeActionProvider) {
        this.codeActionProvider = codeActionProvider;
    }

    @Override
    public CodeActionProvider getCodeAction() {
        return codeActionProvider;
    }

    @Override
    public void setRefactor(RefactorProvider refactorProvider) {
        this.refactorProvider = refactorProvider;
    }

    @Override
    public RefactorProvider getRefactor() {
        return refactorProvider;
    }

    @Override
    public void setSourceGenerating(SourceGeneratingProvider sourceGeneratingProvider) {
        this.sourceGeneratingProvider = sourceGeneratingProvider;
    }

    @Override
    public SourceGeneratingProvider getSourceGenerating() {
        return sourceGeneratingProvider;
    }

    @Override
    public void setCompletion(CompletionProvider completionProvider) {
        this.completionProvider = completionProvider;
    }

    @Override
    public CompletionProvider getCompletion() {
        return completionProvider;
    }

    @Override
    public void setDefinition(DefinitionProvider definitionProvider) {
        this.definitionProvider = definitionProvider;
    }

    @Override
    public DefinitionProvider getDefinition() {
        return definitionProvider;
    }

    @Override
    public void setElement(ElementProvider elementProvider) {
        this.elementProvider = elementProvider;
    }

    @Override
    public ElementProvider getElement() {
        return elementProvider;
    }

    @Override
    public void setFolding(FoldingProvider foldingProvider) {
        this.foldingProvider = foldingProvider;
    }

    @Override
    public FoldingProvider getFolding() {
        return foldingProvider;
    }

    @Override
    public void setFormatting(FormattingProvider formattingProvider) {
        this.formattingProvider = formattingProvider;
    }

    @Override
    public FormattingProvider getFormatting() {
        return formattingProvider;
    }

    @Override
    public void setHighlight(HighlightProvider highlightProvider) {
        this.highlightProvider = highlightProvider;
    }

    @Override
    public HighlightProvider getHighlight() {
        return highlightProvider;
    }

    @Override
    public void setHover(HoverProvider hoverProvider) {
        this.hoverProvider = hoverProvider;
    }

    @Override
    public HoverProvider getHover() {
        return hoverProvider;
    }

    @Override
    public void setImplementation(ImplementationProvider implementationProvider) {
        this.implementationProvider = implementationProvider;
    }

    @Override
    public ImplementationProvider getImplementation() {
        return implementationProvider;
    }

    @Override
    public void setCodeLens(CodeLensProvider codeLensProvider) {
        this.codeLensProvider = codeLensProvider;
    }

    @Override
    public CodeLensProvider getCodeLens() {
        return codeLensProvider;
    }

    @Override
    public void setLint(LintProvider lintProvider) {
        this.lintProvider = lintProvider;
    }

    @Override
    public LintProvider getLint() {
        return lintProvider;
    }

    @Override
    public void setReference(ReferenceProvider referenceProvider) {
        this.referenceProvider = referenceProvider;
    }

    @Override
    public ReferenceProvider getReference() {
        return referenceProvider;
    }

    @Override
    public void setRename(RenameProvider renameProvider) {
        this.renameProvider = renameProvider;
    }

    @Override
    public RenameProvider getRename() {
        return renameProvider;
    }

    @Override
    public void setSignatureHelp(SignatureProvider signatureProvider) {
        this.signatureProvider = signatureProvider;
    }

    @Override
    public SignatureProvider getSignatureHelp() {
        return signatureProvider;
    }

    @Override
    public void setSymbol(SymbolProvider symbolProvider) {
        this.symbolProvider = symbolProvider;
    }

    @Override
    public SymbolProvider getSymbol() {
        return symbolProvider;
    }
}
