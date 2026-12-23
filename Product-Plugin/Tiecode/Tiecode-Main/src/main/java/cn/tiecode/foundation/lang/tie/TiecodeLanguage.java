package cn.tiecode.foundation.lang.tie;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import cn.tiecode.compiler.TCIDEService;
import com.rapid.android.ui.widget.editor.sweetline.SweetLineAnalyzeManager;
import io.github.rosemoe.sora.lang.Language;
import io.github.rosemoe.sora.lang.QuickQuoteHandler;
import io.github.rosemoe.sora.lang.analysis.AnalyzeManager;
import io.github.rosemoe.sora.lang.format.Formatter;
import io.github.rosemoe.sora.lang.smartEnter.NewlineHandler;
import io.github.rosemoe.sora.text.ContentReference;
import io.github.rosemoe.sora.widget.SymbolPairMatch;

public class TiecodeLanguage extends Language {

    public final static String ID = "tiecode";
    private final SweetLineAnalyzeManager analyzer;
    private final TieNewLineHandler[] newLineHandlers;
    private final TiecodeFormatter formatter;

    public TiecodeLanguage() {
        this.analyzer = new SweetLineAnalyzeManager(ID);
        this.newLineHandlers = new TieNewLineHandler[]{new TieNewLineHandler()};
        this.formatter = new TiecodeFormatter();
    }

    @NonNull
    @Override
    public AnalyzeManager getAnalyzeManager() {
        return analyzer;
    }

    @Override
    public int getInterruptionLevel() {
        return 0;
    }

    @Override
    public boolean isCompletionChar(char ch) {
        return ch == '@' || ch == ':' || super.isCompletionChar(ch);
    }

    @Override
    public int getIndentAdvance(@NonNull ContentReference content, int line, int column) {
        int indentAdvance = TCIDEService.indentAdvance(content.getLine(line), column);
        return indentAdvance;
    }

    @Override
    public boolean useTab() {
        return true;
    }

    @NonNull
    @Override
    public Formatter getFormatter() {
        return formatter;
    }

    @Override
    public SymbolPairMatch getSymbolPairs() {
        return new TieSymbolPairMatch();
    }

    @Nullable
    @Override
    public QuickQuoteHandler getQuickQuoteHandler() {
        return super.getQuickQuoteHandler();
    }

    @Nullable
    @Override
    public NewlineHandler[] getNewlineHandlers() {
        return newLineHandlers;
    }

    @Override
    public void destroy() {
        analyzer.destroy();
    }

    @Override
    public String getId() {
        return ID;
    }

    static final class TieSymbolPairMatch extends SymbolPairMatch {
        public TieSymbolPairMatch() {
            super.putPair('{', new SymbolPair("{", "}"));
            super.putPair('[', new SymbolPair("[", "]"));
            super.putPair('"', new SymbolPair("\"", "\""));
            super.putPair('\'', new SymbolPair("'", "'"));
        }
    }
}
