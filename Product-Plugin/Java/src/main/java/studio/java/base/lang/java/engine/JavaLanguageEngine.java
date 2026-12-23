package studio.java.base.lang.java.engine;

import com.rapid.api.lang.engine.DefaultLanguageEngine;

import studio.java.base.lang.java.engine.action.JavaCodeActionProvider;
import studio.java.base.lang.java.engine.completion.JavaCompletionProvider;
import studio.java.base.lang.java.engine.definition.JavaDefinitionProvider;
import studio.java.base.lang.java.engine.folding.JavaFoldingProvider;
import studio.java.base.lang.java.engine.formatting.JavaFormattingProvider;
import studio.java.base.lang.java.engine.generating.JavaSourceGeneratingProvider;
import studio.java.base.lang.java.engine.highlight.JavaHighlightProvider;
import studio.java.base.lang.java.engine.hover.JavaHoverProvider;
import studio.java.base.lang.java.engine.implementation.JavaImplementationProvider;
import studio.java.base.lang.java.engine.lens.JavaCodeLensProvider;
import studio.java.base.lang.java.engine.lint.JavaLintProvider;
import studio.java.base.lang.java.engine.reference.JavaReferenceProvider;
import studio.java.base.lang.java.engine.rename.JavaRenameProvider;
import studio.java.base.lang.java.engine.signature.JavaSignatureProvider;
import studio.java.base.lang.java.engine.symbol.JavaSymbolProvider;

public final class JavaLanguageEngine extends DefaultLanguageEngine {
    private final static JavaLanguageEngine INSTANCE = new JavaLanguageEngine();
    private final JavaLanguageContext context = new JavaLanguageContext();

    public static JavaLanguageEngine getInstance() {
        return INSTANCE;
    }

    @Override
    public JavaLanguageContext getContext() {
        return context;
    }

    public JavaLanguageEngine() {
        setLint(new JavaLintProvider(context));
        setHighlight(new JavaHighlightProvider(context));
        setCompletion(new JavaCompletionProvider(context));
        setHover(new JavaHoverProvider(context));
        setSignatureHelp(new JavaSignatureProvider(context));
        setDefinition(new JavaDefinitionProvider(context));
        setImplementation(new JavaImplementationProvider(context));
        setReference(new JavaReferenceProvider(context));
        setSymbol(new JavaSymbolProvider(context));
        setCodeAction(new JavaCodeActionProvider(context));
        setSourceGenerating(new JavaSourceGeneratingProvider(context));
        setReference(new JavaReferenceProvider(context));
        setCodeLens(new JavaCodeLensProvider(context));
        setRename(new JavaRenameProvider(context));
        setFormatting(new JavaFormattingProvider(context));
        setFolding(new JavaFoldingProvider(context));
    }
}
