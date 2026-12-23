package com.rapid.android.ui.widget.editor.sweetline;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.qiplat.sweetline.IndentGuideLine;
import com.qiplat.sweetline.IndentGuideResult;
import com.qiplat.sweetline.LineAnalyzeResult;
import com.qiplat.sweetline.LineHighlight;
import com.qiplat.sweetline.TextAnalyzer;
import com.qiplat.sweetline.TextLineInfo;
import com.qiplat.sweetline.TokenSpan;
import com.rapid.api.component.widget.editor.HighlightToken;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import io.github.rosemoe.sora.lang.analysis.AsyncIncrementalAnalyzeManager;
import io.github.rosemoe.sora.lang.analysis.IncrementalAnalyzeManager;
import io.github.rosemoe.sora.lang.analysis.StyleReceiver;
import io.github.rosemoe.sora.lang.brackets.BracketsProvider;
import io.github.rosemoe.sora.lang.brackets.OnlineBracketsMatcher;
import io.github.rosemoe.sora.lang.styling.CodeBlock;
import io.github.rosemoe.sora.lang.styling.Span;
import io.github.rosemoe.sora.lang.styling.TextStyle;
import io.github.rosemoe.sora.text.Content;
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;

public class SweetLineAnalyzeManager extends AsyncIncrementalAnalyzeManager<Integer, TokenSpan> {
    private static final char[] BRACKETS = {'(', ')', '[', ']', '{', '}'};
    private static final int BRACKETS_LIMIT = 1000;
    private static final long NORMAL_STYLE = TextStyle.makeStyle(EditorColorScheme.TEXT_NORMAL);

    private final String syntaxName;
    private final BracketsProvider bracketsProvider;
    private TextAnalyzer analyzer;

    public SweetLineAnalyzeManager(String syntaxName) {
        this.syntaxName = syntaxName;
        this.bracketsProvider = new OnlineBracketsMatcher(BRACKETS, BRACKETS_LIMIT);
    }

    @Override
    public void setReceiver(@Nullable StyleReceiver receiver) {
        super.setReceiver(receiver);
        if (receiver != null) {
            receiver.updateBracketProvider(this, bracketsProvider);
        }
    }

    @Override
    public Integer getInitialState() {
        return 0;
    }

    @Override
    public boolean stateEquals(Integer state, Integer another) {
        if (state == null) {
            return another == null;
        }
        return state.equals(another);
    }

    @Override
    public IncrementalAnalyzeManager.LineTokenizeResult<Integer, TokenSpan> tokenizeLine(
            CharSequence line,
            Integer state,
            int lineIndex
    ) {
        TextAnalyzer textAnalyzer = getAnalyzer();
        if (textAnalyzer == null) {
            return fallbackResult(state);
        }
        int startState = state == null ? getInitialState() : state;
        LineAnalyzeResult result = textAnalyzer.analyzeLine(line.toString(), new TextLineInfo(lineIndex, startState));
        if (result == null) {
            return fallbackResult(startState);
        }
        List<Span> spans = toEditorSpans(line, result.highlight);
        return new IncrementalAnalyzeManager.LineTokenizeResult<>(result.endState, null, spans);
    }

    @NonNull
    @Override
    public List<Span> generateSpansForLine(IncrementalAnalyzeManager.LineTokenizeResult<Integer, TokenSpan> tokens) {
        return normalSpans();
    }

    @Override
    public void onAbandonState(Integer state) {
    }

    @Override
    public void onAddState(Integer state) {
    }

    @NonNull
    @Override
    public List<CodeBlock> computeBlocks(@NonNull Content text, @NonNull CodeBlockAnalyzeDelegate delegate) {
        if (delegate.isCancelled()) {
            return Collections.emptyList();
        }
        TextAnalyzer textAnalyzer = getAnalyzer();
        if (textAnalyzer == null || text.getLineCount() == 0) {
            return Collections.emptyList();
        }
        IndentGuideResult result = textAnalyzer.analyzeIndentGuides(text.toString());
        if (result == null || result.guideLines == null || result.guideLines.isEmpty()) {
            return Collections.emptyList();
        }
        List<CodeBlock> blocks = new ArrayList<>(result.guideLines.size());
        int lineCount = text.getLineCount();
        for (IndentGuideLine guideLine : result.guideLines) {
            if (delegate.isCancelled()) {
                return Collections.emptyList();
            }
            if (guideLine == null) {
                continue;
            }
            int startLine = clamp(guideLine.startLine, 0, lineCount - 1);
            int endLine = clamp(guideLine.endLine, 0, lineCount - 1);
            if (startLine >= endLine) {
                continue;
            }
            CodeBlock block = new CodeBlock();
            block.startLine = startLine;
            block.startColumn = clamp(guideLine.column, 0, text.getColumnCount(startLine));
            block.endLine = endLine;
            block.endColumn = clamp(guideLine.column, 0, text.getColumnCount(endLine));
            block.toBottomOfEndLine = false;
            blocks.add(block);
        }
        return blocks;
    }

    private TextAnalyzer getAnalyzer() {
        if (analyzer == null) {
            analyzer = SweetLineEngine.createAnalyzer(syntaxName);
        }
        return analyzer;
    }

    private IncrementalAnalyzeManager.LineTokenizeResult<Integer, TokenSpan> fallbackResult(Integer state) {
        return new IncrementalAnalyzeManager.LineTokenizeResult<>(
                state == null ? getInitialState() : state,
                null,
                normalSpans()
        );
    }

    private List<Span> toEditorSpans(CharSequence line, LineHighlight highlight) {
        List<Span> spans = new ArrayList<>();
        addSpanIfChanged(spans, 0, NORMAL_STYLE);
        if (highlight == null || highlight.spans == null) {
            return spans;
        }
        int lineLength = line.length();
        for (TokenSpan token : highlight.spans) {
            if (token == null || token.range == null || token.range.start == null || token.range.end == null) {
                continue;
            }
            int startColumn = clamp(token.range.start.column, 0, lineLength);
            int endColumn = clamp(token.range.end.column, startColumn, lineLength);
            addSpanIfChanged(spans, startColumn, textStyle(token.styleId));
            if (endColumn < lineLength) {
                addSpanIfChanged(spans, endColumn, NORMAL_STYLE);
            }
        }
        return spans;
    }

    private List<Span> normalSpans() {
        List<Span> spans = new ArrayList<>(1);
        spans.add(Span.obtain(0, NORMAL_STYLE));
        return spans;
    }

    private void addSpanIfChanged(List<Span> spans, int column, long style) {
        if (spans.isEmpty()) {
            spans.add(Span.obtain(column, style));
            return;
        }
        Span last = spans.get(spans.size() - 1);
        if (last.getColumn() == column) {
            last.setStyle(style);
            return;
        }
        if (last.getStyle() != style) {
            spans.add(Span.obtain(column, style));
        }
    }

    private long textStyle(int styleId) {
        SweetLineConfigItem configItem = SweetLineEngine.getStyleConfig(styleId);
        if (configItem != null && (configItem.bold || configItem.italic)) {
            return TextStyle.makeStyle(styleId, 0, configItem.bold, configItem.italic, false);
        }
        if (styleId == HighlightToken.COMMENT) {
            return TextStyle.makeStyle(styleId, 0, false, true, false);
        }
        if (styleId <= 0) {
            return NORMAL_STYLE;
        }
        return TextStyle.makeStyle(styleId);
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
