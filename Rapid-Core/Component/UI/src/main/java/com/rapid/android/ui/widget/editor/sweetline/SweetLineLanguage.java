package com.rapid.android.ui.widget.editor.sweetline;

import androidx.annotation.NonNull;

import io.github.rosemoe.sora.lang.EmptyLanguage;
import io.github.rosemoe.sora.lang.analysis.AnalyzeManager;
import io.github.rosemoe.sora.widget.SymbolPairMatch;

public class SweetLineLanguage extends EmptyLanguage {
    private final String id;
    private final SweetLineAnalyzeManager analyzer;
    private final boolean useTab;
    private final SymbolPairMatch symbolPairs;

    protected SweetLineLanguage(String id, String syntaxName, boolean useTab) {
        this.id = id;
        this.analyzer = new SweetLineAnalyzeManager(syntaxName);
        this.useTab = useTab;
        this.symbolPairs = createSymbolPairs();
    }

    @NonNull
    @Override
    public AnalyzeManager getAnalyzeManager() {
        return analyzer;
    }

    @Override
    public int getInterruptionLevel() {
        return INTERRUPTION_LEVEL_STRONG;
    }

    @Override
    public boolean useTab() {
        return useTab;
    }

    @Override
    public SymbolPairMatch getSymbolPairs() {
        return symbolPairs;
    }

    @Override
    public void destroy() {
        analyzer.destroy();
    }

    @Override
    public String getId() {
        return id;
    }

    private SymbolPairMatch createSymbolPairs() {
        SymbolPairMatch match = new SymbolPairMatch();
        match.putPair('(', new SymbolPairMatch.SymbolPair("(", ")"));
        match.putPair('{', new SymbolPairMatch.SymbolPair("{", "}"));
        match.putPair('[', new SymbolPairMatch.SymbolPair("[", "]"));
        match.putPair('"', new SymbolPairMatch.SymbolPair("\"", "\""));
        match.putPair('\'', new SymbolPairMatch.SymbolPair("'", "'"));
        return match;
    }
}
