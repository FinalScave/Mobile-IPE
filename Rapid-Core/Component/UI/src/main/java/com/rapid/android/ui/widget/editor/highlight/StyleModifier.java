package com.rapid.android.ui.widget.editor.highlight;

import com.rapid.api.lang.engine.highlight.DocumentHighlight;
import com.rapid.api.lang.engine.symbol.DocumentSymbol;
import com.rapid.framework.data.document.Range;

import java.util.List;
import java.util.ArrayList;

import io.github.rosemoe.sora.lang.styling.Span;
import io.github.rosemoe.sora.lang.styling.Spans;
import io.github.rosemoe.sora.lang.styling.Styles;
import io.github.rosemoe.sora.lang.styling.TextStyle;
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;

public final class StyleModifier {

    public static List<ModifiedSpan> modifyHighLights(Styles styles, List<DocumentHighlight> highlights) {
        List<ModifiedSpan> modifiedSpans = new ArrayList<>();
        if (styles == null || highlights == null || highlights.isEmpty()) {
            return modifiedSpans;
        }
        Spans.Reader reader = styles.spans.read();
        for (DocumentHighlight highlight : highlights) {
            if (highlight == null || highlight.range == null || highlight.range.start == null) {
                continue;
            }
            Range range = highlight.range;
            int startLine = range.start.line;
            int startColumn = range.start.character;
            List<Span> lineSpans;
            try {
                lineSpans = reader.getSpansOnLine(startLine);
            } catch (Throwable ignore) {
                continue;
            }
            for (int i = 0, size = lineSpans.size(); i < size; i++) {
                Span span = lineSpans.get(i);
                if (span.getColumn() == startColumn) {
                    modifiedSpans.add(new ModifiedSpan(span, span.getStyle()));
                    span.setStyle(TextStyle.makeStyle(
                            highlight.color,
                            0,
                            highlight.bold,
                            highlight.italic,
                            highlight.strikeThrough
                    ));
                }
            }
        }
        return modifiedSpans;
    }

    public static void restoreModifiedSpans(List<ModifiedSpan> modifiedSpans) {
        if (modifiedSpans == null || modifiedSpans.isEmpty()) {
            return;
        }
        for (int i = modifiedSpans.size() - 1; i >= 0; i--) {
            ModifiedSpan modifiedSpan = modifiedSpans.get(i);
            if (modifiedSpan != null && modifiedSpan.span != null) {
                modifiedSpan.span.setStyle(modifiedSpan.originalStyle);
            }
        }
    }

    public static void modifyLinks(Styles styles, List<DocumentSymbol> linkSymbols) {
        Spans.Reader reader = styles.spans.read();
        for (DocumentSymbol linkSymbol : linkSymbols) {
            Range range = linkSymbol.range;
            int startLine = range.start.line;
            int startColumn = range.start.character;
            List<Span> lineSpans = reader.getSpansOnLine(startLine);
            for (int i = 0, size = lineSpans.size(); i < size; i++) {
                Span lineSpan = lineSpans.get(i);
                if (lineSpan.getColumn() == startColumn) {
                    lineSpan.setStyle(StyleMaker.make(EditorColorScheme.CLASS));
                }
            }
        }
    }

    public static final class ModifiedSpan {
        private final Span span;
        private final long originalStyle;

        private ModifiedSpan(Span span, long originalStyle) {
            this.span = span;
            this.originalStyle = originalStyle;
        }
    }
}
