package com.rapid.android.ui.widget.editor;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.View;
import android.widget.Toast;

import com.rapid.android.ui.widget.editor.completion.QiEditorAutoCompletion;
import com.rapid.android.ui.widget.editor.event.ContentChangeFinishEvent;
import com.rapid.android.ui.widget.editor.highlight.StyleModifier;
import com.rapid.android.ui.widget.editor.panel.DocumentPanel;
import com.rapid.android.ui.widget.editor.panel.InspirationPanel;
import com.rapid.api.component.widget.editor.Editor;
import com.rapid.api.component.widget.editor.EditorAppearance;
import com.rapid.api.component.widget.editor.EditorTheme;
import com.rapid.api.component.widget.window.DataSavable;
import com.rapid.api.component.widget.window.Navigable;
import com.rapid.api.component.widget.window.StateRecoverable;
import com.rapid.api.ext.file.VirtualFileReader;
import com.rapid.api.ext.file.VirtualFileWriter;
import com.rapid.api.lang.Language;
import com.rapid.api.lang.engine.baseModel.DocumentPosition;
import com.rapid.api.lang.engine.baseModel.DocumentRange;
import com.rapid.api.lang.engine.baseModel.TextEdit;
import com.rapid.api.lang.engine.highlight.DocumentHighlight;
import com.rapid.api.lang.engine.hover.Hover;
import com.rapid.api.lang.engine.lint.Diagnostic;
import com.rapid.api.lang.engine.lint.DiagnosticSeverity;
import com.rapid.api.lang.engine.signature.SignatureHelp;
import com.rapid.api.lang.engine.symbol.DocumentSymbol;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.data.document.Range;
import com.rapid.framework.vfs.VirtualFile;
import com.qiplat.open.ui.util.VibratorUtils;
import com.rapid.util.file.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import io.github.rosemoe.sora.event.ContentChangeEvent;
import io.github.rosemoe.sora.event.SelectionChangeEvent;
import io.github.rosemoe.sora.lang.analysis.StyleUpdateRange;
import io.github.rosemoe.sora.lang.diagnostic.DiagnosticRegion;
import io.github.rosemoe.sora.lang.diagnostic.DiagnosticsContainer;
import io.github.rosemoe.sora.lang.styling.Styles;
import io.github.rosemoe.sora.text.CharPosition;
import io.github.rosemoe.sora.text.Content;
import io.github.rosemoe.sora.text.ContentLine;
import io.github.rosemoe.sora.text.Cursor;
import io.github.rosemoe.sora.util.TextEditUtils;
import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.widget.DirectAccessProps;
import io.github.rosemoe.sora.widget.EditorSearcher;
import io.github.rosemoe.sora.widget.component.EditorAutoCompletion;

public class QiCodeEditor extends CodeEditor implements
        Editor, DataSavable, Navigable, StateRecoverable<EditorState> {
    private final Context mContext;
    private DocumentPanel documentPanel;
    private InspirationPanel inspirationPanel;
    private List<Diagnostic> diagnostics;
    private EditorTheme theme;
    private VirtualFile virtualFile;
    private Bundle bundle;
    private boolean navMode;
    private int contentVersion;
    private boolean contentChanged;
    private boolean isPanelDisabled;
    private List<DocumentHighlight> semanticHighlights;
    private Styles semanticHighlightStyles;
    private final List<StyleModifier.ModifiedSpan> semanticHighlightSpans = new ArrayList<>();

    public QiCodeEditor(final Context context) {
        this(context, null);
    }

    public QiCodeEditor(final Context context, AttributeSet attrs) {
        super(context, attrs);
        mContext = context;
        initView();
    }

    @Override
    public void afterInsert(Content content, int startLine, int startColumn, int endLine, int endColumn, CharSequence insertedContent) {
        super.afterInsert(content, startLine, startColumn, endLine, endColumn, insertedContent);
        var start = getText().getIndexer().getCharPosition(startLine, startColumn);
        var end = getText().getIndexer().getCharPosition(endLine, endColumn);
        dispatchEvent(new ContentChangeFinishEvent(this, ContentChangeEvent.ACTION_INSERT, start, end, insertedContent));
    }

    @Override
    public void afterDelete(Content content, int startLine, int startColumn, int endLine, int endColumn, CharSequence deletedContent) {
        super.afterDelete(content, startLine, startColumn, endLine, endColumn, deletedContent);
        var start = getText().getIndexer().getCharPosition(startLine, startColumn);
        var end = start.fromThis();
        end.column = endColumn;
        end.line = endLine;
        end.index = start.index + deletedContent.length();
        dispatchEvent(new ContentChangeFinishEvent(this, ContentChangeEvent.ACTION_DELETE, start, end, deletedContent));
    }

    @Override
    public void gotoPosition(int line, int column) {
        if (line >= getLineCount()) {
            line = getLineCount() - 1;
        }
        setSelectionAround(line, column);
        ensurePositionVisible(line, column);
    }

    @Override
    public VirtualFile getVirtualFile() {
        return virtualFile;
    }

    @Override
    public EditorState getState() {
        float textSizePx = getTextSizePx();
        if (Float.compare(textSizePx, 0) == 0) {
            textSizePx = 15f;
        }
        return new EditorState(
                getCursor().getLeftLine(),
                getCursor().getLeftColumn(),
                getOffsetX(),
                getOffsetY(),
                textSizePx
        );
    }

    @Override
    public void loadState(EditorState state) {
        setSelectionAround(state.line, state.column);
        getScroller().startScroll(state.scrollX, state.scrollY, 0, 0);
        setTextSizePx(state.textSize);
    }

    @Override
    public void onClose() {
        save();
    }

    @Override
    public View getView() {
        return this;
    }

    @Override
    public String getName() {
        return virtualFile.getName();
    }

    @Override
    public String getChannel() {
        return CHANNEL_DEFAULT;
    }

    @Override
    public void openVirtualFile(VirtualFile virtualFile) {
        this.virtualFile = virtualFile;
        this.bundle = new Bundle();
        this.bundle.putSerializable(Editor.COMPLETION_URI, this.virtualFile.asURI());

        VirtualFileReader.readString(virtualFile, this::setText);
        if (virtualFile.isReadOnly()) {
            setEditable(false);
        }
    }

    @Override
    public void updateVirtualFile(VirtualFile virtualFile) {
        this.virtualFile = virtualFile;
        this.bundle.putSerializable(Editor.COMPLETION_URI, virtualFile.asURI());
    }

    @Override
    public boolean save() {
        if (!contentChanged) {
            return true;
        }
        VirtualFileWriter.writeString(virtualFile, getText().toString(), variant -> {
            if (variant.isTrue()) {
                contentChanged = false;
            }
        });
        return true;
    }

    @Override
    public void setSelectionAround(int line, int column) {
        if (column < 0) {
            column = 0;
        }
        super.setSelectionAround(line, column);
        requestFocus();
    }

    @Override
    public void setTheme(EditorTheme theme) {
        this.theme = theme;
        setSchemaColors();
        EditorAppearance appearance = theme.getAppearance();
        Typeface font = appearance.getTypeface();
        if (font != null) {
            setTypefaceText(font);
            setTypefaceLineNumber(font);
        }
        setLineSpacingMultiplier(appearance.lineSpacing);
        invalidate();
    }

    @Override
    public void setStyles(Styles styles) {
        applySemanticHighlights(styles);
        super.setStyles(styles);
    }

    @Override
    public void updateStyles(Styles styles, StyleUpdateRange range) {
        applySemanticHighlights(styles);
        super.updateStyles(styles, range);
    }

    @Override
    public Language getLanguage() {
        return getEditorLanguage();
    }

    @Override
    public void setLanguage(Language language) {
        setEditorLanguage((io.github.rosemoe.sora.lang.Language) language);
    }

    @Override
    public int getContentVersion() {
        return contentVersion;
    }

    @Override
    public Position getCursorPosition() {
        Cursor cursor = getCursor();
        int line = cursor.getLeftLine();
        int column = cursor.getLeftColumn();
        int index = cursor.getLeft();
        return new Position(line, column, index);
    }

    @Override
    public DocumentPosition getCursorDocumentPosition() {
        return new DocumentPosition(virtualFile, getCursorPosition());
    }

    @Override
    public DocumentRange getCursorDocumentRange() {
        Cursor cursor = getCursor();
        int leftLine = cursor.getLeftLine();
        int leftColumn = cursor.getLeftColumn();
        int leftIndex = cursor.getLeft();
        int rightLine = cursor.getRightLine();
        int rightColumn = cursor.getRightColumn();
        int rightIndex = cursor.getRight();
        return new DocumentRange(virtualFile, new Range(
                new Position(leftLine, leftColumn, leftIndex),
                new Position(rightLine, rightColumn, rightIndex)
        ));
    }

    @Override
    public List<Diagnostic> queryCursorDiagnostics() {
        List<Diagnostic> result = new ArrayList<>();
        queryDiagnostic(result, getCursor().getLeft());
        return result;
    }

    @Override
    public void showInspiration() {
        Cursor cursor = getCursor();
        inspirationPanel.show(cursor.getLeftLine(), cursor.getLeftColumn());
    }

    @Override
    public void setInspirationListener(OnClickListener listener) {
        inspirationPanel.setInspirationListener(listener);
    }

    @Override
    public void showHover(Hover hover) {
        checkShowing();
        documentPanel.showHover(hover.contents, getCursor().getLeftLine(), getCursor().getLeftColumn());
    }

    @Override
    public void showSignatureHelp(SignatureHelp help) {
        checkShowing();
        if (help == null) {
            return;
        }
        documentPanel.showSignatureHelp(help, getCursor().getLeftLine(), getCursor().getLeftColumn());
    }

    @Override
    public void showDiagnostics(List<Diagnostic> diagnostics) {
        if (diagnostics == null || diagnostics.isEmpty()) {
            this.diagnostics = null;
            this.clearDiagnostics();
            setDiagnostics(null);
            return;
        }
        setDiagnosticList(diagnostics);
        DiagnosticsContainer container = new DiagnosticsContainer();
        for (Diagnostic it : diagnostics) {
            if (it.range == Range.NONE) {
                continue;
            }
            short severity = DiagnosticRegion.SEVERITY_ERROR;
            switch (it.severity) {
                case DiagnosticSeverity.ERROR:
                    severity = DiagnosticRegion.SEVERITY_ERROR;
                    break;
                case DiagnosticSeverity.WARNING:
                case DiagnosticSeverity.INFO:
                case DiagnosticSeverity.HINT:
                    severity = DiagnosticRegion.SEVERITY_WARNING;
                    break;
                case DiagnosticSeverity.TYPO:
                    severity = DiagnosticRegion.SEVERITY_TYPO;
                    break;
            }
            Position startPos = it.range.start;
            Position endPos = it.range.end;
            try {
                if (startPos.index == -1) {
                    int maxColumn = getText().getColumnCount(startPos.line);
                    startPos.index = getCursor().getIndexer().getCharIndex(
                            startPos.line, Math.min(startPos.character, maxColumn)
                    );
                }
                if (endPos.index == -1) {
                    int maxColumn = getText().getColumnCount(endPos.line);
                    endPos.index = getCursor().getIndexer().getCharIndex(
                            endPos.line, Math.min(endPos.character, maxColumn)
                    );
                }
                DiagnosticRegion region = new DiagnosticRegion(it.range.start.index, it.range.end.index, severity);
                container.addDiagnostic(region);
            } catch (Throwable ignored) {
                //忽略错误
            }
        }
        setDiagnostics(container);
    }

    @Override
    public void showDocumentLinks(List<DocumentSymbol> links) {
        Styles styles = getStyles();
        if (styles == null) {
            return;
        }
        try {
            StyleModifier.modifyLinks(styles, links);
            updateStyles(styles, null);
        } catch (Throwable ignore) {
        }
    }

    @Override
    public void hidePanels() {
        if (documentPanel.isShowing()) {
            documentPanel.dismiss();
        }
        if (inspirationPanel.isShowing()) {
            inspirationPanel.dismiss();
        }
    }

    @Override
    public void setDisablePanels(boolean disabled) {
        this.isPanelDisabled = disabled;
    }

    @Override
    public void doTextEdits(List<TextEdit> edits) {
        TextEditUtils.performTextEdits(this, edits);
    }

    @Override
    public void highlights(List<DocumentHighlight> highlights) {
        if (highlights == null || highlights.isEmpty()) {
            semanticHighlights = null;
            clearAppliedSemanticHighlights();
            return;
        }
        semanticHighlights = copyHighlights(highlights);
        refreshSemanticHighlights();
    }

    private void refreshSemanticHighlights() {
        Styles styles = getStyles();
        if (styles == null) {
            return;
        }
        applySemanticHighlights(styles);
        super.updateStyles(styles, null);
    }

    private void applySemanticHighlights(Styles styles) {
        if (styles == null) {
            semanticHighlightSpans.clear();
            semanticHighlightStyles = null;
            return;
        }
        restoreAppliedSemanticHighlights(styles);
        if (semanticHighlights == null || semanticHighlights.isEmpty()) {
            return;
        }
        try {
            semanticHighlightSpans.addAll(StyleModifier.modifyHighLights(styles, semanticHighlights));
            semanticHighlightStyles = styles;
        } catch (Throwable ignore) {
        }
    }

    private void clearAppliedSemanticHighlights() {
        Styles styles = getStyles();
        if (styles == null) {
            semanticHighlightSpans.clear();
            semanticHighlightStyles = null;
            return;
        }
        restoreAppliedSemanticHighlights(styles);
        super.updateStyles(styles, null);
    }

    private void restoreAppliedSemanticHighlights(Styles styles) {
        if (semanticHighlightStyles == styles) {
            StyleModifier.restoreModifiedSpans(semanticHighlightSpans);
        }
        semanticHighlightSpans.clear();
        semanticHighlightStyles = null;
    }

    private List<DocumentHighlight> copyHighlights(List<DocumentHighlight> highlights) {
        List<DocumentHighlight> result = new ArrayList<>();
        for (DocumentHighlight highlight : highlights) {
            DocumentHighlight copied = copyHighlight(highlight);
            if (copied != null) {
                result.add(copied);
            }
        }
        return result;
    }

    private DocumentHighlight copyHighlight(DocumentHighlight highlight) {
        if (highlight == null || highlight.range == null || highlight.range.start == null) {
            return null;
        }
        DocumentHighlight copied = new DocumentHighlight();
        copied.range = new Range(
                new Position(highlight.range.start),
                highlight.range.end == null ? null : new Position(highlight.range.end)
        );
        copied.color = highlight.color;
        copied.bold = highlight.bold;
        copied.italic = highlight.italic;
        copied.strikeThrough = highlight.strikeThrough;
        return copied;
    }

    private void updateSemanticHighlightsOnTextChange(ContentChangeEvent event) {
        if (semanticHighlights == null || semanticHighlights.isEmpty()) {
            return;
        }
        if (event.getAction() == ContentChangeEvent.ACTION_INSERT) {
            shiftSemanticHighlightsOnInsert(event.getChangeStart(), event.getChangeEnd());
        } else if (event.getAction() == ContentChangeEvent.ACTION_DELETE) {
            shiftSemanticHighlightsOnDelete(event.getChangeStart(), event.getChangeEnd());
        }
    }

    private void shiftSemanticHighlightsOnInsert(CharPosition start, CharPosition end) {
        for (DocumentHighlight highlight : semanticHighlights) {
            if (!isHighlightRangeValid(highlight)) {
                continue;
            }
            shiftPositionOnInsert(highlight.range.start, start, end);
            shiftPositionOnInsert(highlight.range.end, start, end);
        }
    }

    private void shiftSemanticHighlightsOnDelete(CharPosition start, CharPosition end) {
        for (int i = semanticHighlights.size() - 1; i >= 0; i--) {
            DocumentHighlight highlight = semanticHighlights.get(i);
            if (!isHighlightRangeValid(highlight)) {
                semanticHighlights.remove(i);
                continue;
            }
            shiftPositionOnDelete(highlight.range.start, start, end);
            shiftPositionOnDelete(highlight.range.end, start, end);
            if (comparePosition(highlight.range.start, highlight.range.end) >= 0) {
                semanticHighlights.remove(i);
            }
        }
    }

    private boolean isHighlightRangeValid(DocumentHighlight highlight) {
        return highlight != null
                && highlight.range != null
                && highlight.range.start != null
                && highlight.range.end != null;
    }

    private void shiftPositionOnInsert(Position position, CharPosition start, CharPosition end) {
        if (position == null || comparePosition(position, start) < 0) {
            return;
        }
        position.index = -1;
        if (start.line == end.line) {
            if (position.line == start.line) {
                position.character += end.column - start.column;
            }
            return;
        }
        int lineDelta = end.line - start.line;
        if (position.line == start.line) {
            position.line += lineDelta;
            position.character = position.character - start.column + end.column;
        } else if (position.line > start.line) {
            position.line += lineDelta;
        }
    }

    private void shiftPositionOnDelete(Position position, CharPosition start, CharPosition end) {
        if (position == null || comparePosition(position, start) < 0) {
            return;
        }
        position.index = -1;
        if (comparePosition(position, end) < 0) {
            position.line = start.line;
            position.character = start.column;
            return;
        }
        if (start.line == end.line) {
            if (position.line == start.line) {
                position.character -= end.column - start.column;
            }
            return;
        }
        int lineDelta = end.line - start.line;
        if (position.line == end.line) {
            position.line = start.line;
            position.character = start.column + position.character - end.column;
        } else if (position.line > end.line) {
            position.line -= lineDelta;
        }
    }

    private int comparePosition(Position position, CharPosition charPosition) {
        if (position.line != charPosition.line) {
            return position.line - charPosition.line;
        }
        return position.character - charPosition.column;
    }

    private int comparePosition(Position first, Position second) {
        if (first.line != second.line) {
            return first.line - second.line;
        }
        return first.character - second.character;
    }

    @Override
    public void setTextFromFile(File file) {
        try {
            String text = FileUtils.readFile(file);
            setText(text, bundle);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public CharSequence getSelectedText() {
        if (!isSelected()) {
            return null;
        }
        int left = getCursor().getLeft();
        int right = getCursor().getRight();
        return getText().subSequence(left, right);
    }

    @Override
    public void startNavigation() {
        if (virtualFile.isReadOnly()) {
            return;
        }
        navMode = true;
        setEditable(false);
    }

    @Override
    public void finishNavigation() {
        if (virtualFile.isReadOnly()) {
            return;
        }
        navMode = false;
        setEditable(true);
    }

    @Override
    public boolean isNavigationMode() {
        if (virtualFile.isReadOnly()) {
            return false;
        }
        return navMode;
    }

    @Override
    public void format() {
        if (isEditable()) {
            VibratorUtils.click(mContext);
            formatCodeAsync();
        } else {
            Toast.makeText(mContext, "当前为不可编辑模式", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void copyLine() {
        if (isEditable()) {
            Content content = getText();
            int line = getCursor().getLeftLine();
            ContentLine text = content.getLine(line);
            content.insert(line, text.length(), "\n" + text);
        } else {
            Toast.makeText(mContext, "当前为不可编辑模式", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void deleteLine() {
        if (isEditable()) {
            Content content = getText();
            int line = getCursor().getLeftLine();
            int endLine = line + 1;
            int endColumn = 0;
            if (endLine == content.getLineCount()) {
                endLine = line;
                endColumn = content.getColumnCount(endLine);
            }
            content.delete(line, 0, endLine, endColumn);
        } else {
            Toast.makeText(mContext, "当前为不可编辑模式", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void insertText(int line, int column, String text) {
        getText().insert(line, column, text);
    }

    @Override
    public boolean canSearch() {
        return true;
    }

    @Override
    public void search(String text) {
        search(text, false, false);
    }

    @Override
    public void search(String text, boolean ignoreCase, boolean useRegex) {
        EditorSearcher searcher = getSearcher();
        if (!text.isEmpty()) {
            try {
                searcher.search(text, new EditorSearcher.SearchOptions(ignoreCase, useRegex));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void stopSearch() {
        getSearcher().stopSearch();
    }

    @Override
    public boolean gotoPrevious() {
        EditorSearcher searcher = getSearcher();
        if (searcher.hasQuery()) {
            return searcher.gotoPrevious();
        }
        return false;
    }

    @Override
    public boolean gotoNext() {
        EditorSearcher searcher = getSearcher();
        if (searcher.hasQuery()) {
            return searcher.gotoNext();
        }
        return false;
    }

    @Override
    public boolean canReplace() {
        return isEditable();
    }

    @Override
    public void replaceThis(String replacement) {
        EditorSearcher searcher = getSearcher();
        if (searcher.hasQuery()) {
            searcher.replaceCurrentMatch(replacement);
        }
    }

    @Override
    public void replaceAll(String replacement) {
        EditorSearcher searcher = getSearcher();
        if (searcher.hasQuery()) {
            searcher.replaceAll(replacement);
        }
    }

    @Override
    public void replaceAll(String replacement, Runnable whenFinished) {
        EditorSearcher searcher = getSearcher();
        if (searcher.hasQuery()) {
            searcher.replaceAll(replacement, whenFinished);
        }
    }

    private void initView() {
        DirectAccessProps props = getProps();
        props.indicatorWaveLength = 12f;
        props.indicatorWaveWidth = 1.5f;
        props.useICULibToSelectWords = false;
        setTextSize(14f);
        setDividerWidth(1f);
        setBlockLineWidth(0.8f);
        setLineSpacingMultiplier(1.4f);
        //setCursorAnimationEnabled(false);
        //替换代码提示
        replaceComponent(EditorAutoCompletion.class, new QiEditorAutoCompletion(this));

        this.documentPanel = new DocumentPanel(this);
        this.inspirationPanel = new InspirationPanel(this);

        subscribeEvent(ContentChangeEvent.class, (event, unsubscribe) -> {
            if (event.getAction() == ContentChangeEvent.ACTION_SET_NEW_TEXT) {
                semanticHighlights = null;
                semanticHighlightSpans.clear();
                semanticHighlightStyles = null;
                return;
            }
            contentChanged = true;
            contentVersion++;
            updateSemanticHighlightsOnTextChange(event);
        });
        subscribeEvent(SelectionChangeEvent.class, (event, unsubscribe) -> {
            if (isPanelDisabled) {
                return;
            }
            if (event.getCause() == SelectionChangeEvent.CAUSE_TAP) {
                List<Diagnostic> diagnostics = new ArrayList<>();
                Cursor cursor = getCursor();
                int index = cursor.getLeft();
                int line = cursor.getLeftLine();
                int column = cursor.getLeftColumn();
                int size = queryDiagnostic(diagnostics, index);
                if (size > 0) {
                    checkShowing();
                    documentPanel.showDiagnostics(diagnostics, line, column);
                }
            }
        });
        Typeface typeface = Typeface.createFromAsset(getContext().getAssets(), "fonts/consolas.ttf");
        setTypefaceText(typeface);
        setTypefaceLineNumber(typeface);
        documentPanel.setTypeface(typeface);
    }

    private void setDiagnosticList(List<Diagnostic> diagnostics) {
        this.diagnostics = diagnostics;
    }

    private void clearDiagnostics() {
        this.diagnostics = null;
    }

    private int queryDiagnostic(List<Diagnostic> result, int cursor) {
        if (diagnostics == null) {
            return 0;
        }
        for (Diagnostic diagnostic : diagnostics) {
            if (diagnostic.range.start.index <= cursor && diagnostic.range.end.index >= cursor) {
                result.add(diagnostic);
            }
        }
        return result.size();
    }

    private void checkShowing() {
        if (documentPanel.isShowing()) {
            documentPanel.dismiss();
        }
    }

    private void setSchemaColors() {
        setColorScheme(new QiEditorColorSchema(theme));
    }
}
