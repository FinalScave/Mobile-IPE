package studio.java.base.lang.groovy;

import static studio.java.base.lang.groovy.GroovyToken.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.IOException;

import io.github.rosemoe.sora.lang.EmptyLanguage;
import io.github.rosemoe.sora.lang.Language;
import io.github.rosemoe.sora.lang.analysis.AnalyzeManager;
import io.github.rosemoe.sora.lang.format.Formatter;
import io.github.rosemoe.sora.lang.smartEnter.NewlineHandler;
import io.github.rosemoe.sora.text.ContentReference;
import io.github.rosemoe.sora.widget.SymbolPairMatch;

public class GroovyLanguage extends Language {
    public final static String ID = "groovy";
    private GroovyAnalyzer analyzer = new GroovyAnalyzer();
    private NewlineHandler[] newlineHandlers = {new GroovyNewLineHandler()};

    @Override
    public String getId() {
        return ID;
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
    public int getIndentAdvance(@NonNull ContentReference content, int line, int column) {
        int width = 0;
        GroovyTokenizer tokenizer = new GroovyTokenizer(content.getLine(line));
        int token;
        loop:
        while (true) {
            try {
                if ((token = tokenizer.yylex()) == EOF) break;
                switch (token) {
                    case LBRACE:
                        width += 4;
                        break loop;
                    case RBRACE:
                        //width--;
                        break loop;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return width;
    }

    @Override
    public boolean useTab() {
        return true;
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
        return newlineHandlers;
    }
}
