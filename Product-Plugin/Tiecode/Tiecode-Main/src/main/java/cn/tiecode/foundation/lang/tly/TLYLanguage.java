package cn.tiecode.foundation.lang.tly;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.rapid.android.ui.widget.editor.sweetline.SweetLineLanguage;

import cn.tiecode.compiler.TCIDEService;
import io.github.rosemoe.sora.lang.EmptyLanguage;
import io.github.rosemoe.sora.lang.format.Formatter;
import io.github.rosemoe.sora.lang.smartEnter.NewlineHandler;
import io.github.rosemoe.sora.text.ContentReference;
import io.github.rosemoe.sora.widget.SymbolPairMatch;

public class TLYLanguage extends SweetLineLanguage {
    public final static String ID = "tly";

    public TLYLanguage() {
        super(ID, ID, true);
    }

    @Override
    public int getIndentAdvance(@NonNull ContentReference content, int line, int column) {
        int indentAdvance = TCIDEService.indentAdvance(content.getLine(line), column);
        return indentAdvance;
    }

    @Override
    public boolean isCompletionChar(char ch) {
        return ch == '@' || ch == '{' || ch == ',' || ch == '=' || super.isCompletionChar(ch);
    }

    @Override
    public boolean useTab() {
        return true;
    }

    @Override
    public Formatter getFormatter() {
        return EmptyLanguage.EmptyFormatter.INSTANCE;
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
        return ID;
    }
}
