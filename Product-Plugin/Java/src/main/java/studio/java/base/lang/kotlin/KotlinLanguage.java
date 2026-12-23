package studio.java.base.lang.kotlin;

import static studio.java.base.lang.java.JavaToken.EOF;
import static studio.java.base.lang.java.JavaToken.LBRACE;
import static studio.java.base.lang.java.JavaToken.RBRACE;

import androidx.annotation.NonNull;

import com.rapid.android.ui.widget.editor.sweetline.SweetLineLanguage;
import com.rapid.api.lang.Language;
import studio.java.base.lang.java.JavaFormatter;
import studio.java.base.lang.java.JavaNewLineHandler;
import studio.java.base.lang.java.JavaTokenizer;

import java.io.IOException;

import io.github.rosemoe.sora.lang.format.Formatter;
import io.github.rosemoe.sora.lang.smartEnter.NewlineHandler;
import io.github.rosemoe.sora.text.ContentReference;

public class KotlinLanguage extends SweetLineLanguage implements Language {
    public static final String ID = "kotlin";
    private final NewlineHandler[] handlers;
    private final JavaFormatter formatter;

    public KotlinLanguage() {
        super(ID, ID, false);
        handlers = new NewlineHandler[1];
        handlers[0] = new JavaNewLineHandler();
        this.formatter = new JavaFormatter();
    }

    @Override
    public int getIndentAdvance(@NonNull ContentReference content, int line, int column) {
        int width = 0;
        JavaTokenizer tokenizer = new JavaTokenizer(content.getLine(line));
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
        return false;
    }

    @Override
    public NewlineHandler[] getNewlineHandlers() {
        return handlers;
    }

    @NonNull
    @Override
    public Formatter getFormatter() {
        return formatter;
    }

    @Override
    public String getId() {
        return ID;
    }
}
