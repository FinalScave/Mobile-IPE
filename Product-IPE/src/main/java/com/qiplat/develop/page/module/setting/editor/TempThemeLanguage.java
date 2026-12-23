package com.qiplat.develop.page.module.setting.editor;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.rapid.api.component.widget.editor.SampleCode;

import java.util.List;

import io.github.rosemoe.sora.lang.EmptyLanguage;
import io.github.rosemoe.sora.lang.Language;
import io.github.rosemoe.sora.lang.analysis.AnalyzeManager;
import io.github.rosemoe.sora.lang.analysis.SimpleAnalyzeManager;
import io.github.rosemoe.sora.lang.format.Formatter;
import io.github.rosemoe.sora.lang.smartEnter.NewlineHandler;
import io.github.rosemoe.sora.lang.styling.MappedSpans;
import io.github.rosemoe.sora.lang.styling.Span;
import io.github.rosemoe.sora.lang.styling.Spans;
import io.github.rosemoe.sora.lang.styling.Styles;
import io.github.rosemoe.sora.lang.styling.TextStyle;
import io.github.rosemoe.sora.text.ContentReference;
import io.github.rosemoe.sora.widget.SymbolPairMatch;

public class TempThemeLanguage extends Language {
    private TempAnalyzer tempAnalyzer;

    public TempThemeLanguage(SampleCode sampleCode) {
        this.tempAnalyzer = new TempAnalyzer(sampleCode);
    }

    @NonNull
    @Override
    public AnalyzeManager getAnalyzeManager() {
        return tempAnalyzer;
    }

    @Override
    public int getInterruptionLevel() {
        return 0;
    }

    @Override
    public int getIndentAdvance(@NonNull ContentReference content, int line, int column) {
        return 0;
    }

    @Override
    public boolean useTab() {
        return false;
    }

    @Override
    public Formatter getFormatter() {
        return new EmptyLanguage.EmptyFormatter();
    }

    @Override
    public SymbolPairMatch getSymbolPairs() {
        return new SymbolPairMatch.DefaultSymbolPairs();
    }

    @Nullable
    @Override
    public NewlineHandler[] getNewlineHandlers() {
        return null;
    }

    @Override
    public String getId() {
        return "temp-theme";
    }

    public static class TempAnalyzer extends SimpleAnalyzeManager<Void> {
        private SampleCode sampleCode;

        public TempAnalyzer(SampleCode sampleCode) {
            this.sampleCode = sampleCode;
        }

        @Override
        protected Styles analyze(StringBuilder text, SimpleAnalyzeManager<Void>.Delegate<Void> delegate) {
            MappedSpans.Builder builder = new MappedSpans.Builder();
            List<SampleCode.HighlightPosition> highlightPositions = sampleCode.getHighlightPositions();
            for (SampleCode.HighlightPosition highlight : highlightPositions) {
                Span span = Span.obtain(highlight.position.character,
                        TextStyle.makeStyle(highlight.highlightToken));
                builder.add(highlight.position.line, span);
            }
            int line = highlightPositions.get(highlightPositions.size() - 1).position.line;
            builder.determine(line);

            MappedSpans spans = builder.build();
            return new Styles(spans, false);
        }
    }
}
