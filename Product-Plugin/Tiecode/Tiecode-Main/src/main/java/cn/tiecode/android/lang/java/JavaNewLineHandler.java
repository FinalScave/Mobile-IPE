package cn.tiecode.android.lang.java;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import io.github.rosemoe.sora.lang.smartEnter.NewlineHandleResult;
import io.github.rosemoe.sora.lang.smartEnter.NewlineHandler;
import io.github.rosemoe.sora.lang.styling.Styles;
import io.github.rosemoe.sora.text.CharPosition;
import io.github.rosemoe.sora.text.Content;
import io.github.rosemoe.sora.text.ContentLine;

/**
 * Java换行处理器
 * @author Scave
 */
public class JavaNewLineHandler implements NewlineHandler {

    private final static int MODE_BRACE = 0;
    private final static int MODE_COMMENT = 1;

    private int mode;

    @Override
    public boolean matchesRequirement(@NonNull Content text, @NonNull CharPosition position, @Nullable Styles style) {
        if (position.column < 1) {
            return false;
        }
        mode = -1;
        ContentLine line = text.getLine(position.line);
        char left = line.charAt(position.column - 1);
        char right = line.charAt(position.column);
        if (left == '{' && right == '}') {
            mode = MODE_BRACE;
            return true;
        }
        char ch = getFirstRealChar(line);
        if (ch == '*' && getLastRealChar(line) != '/') {
            mode = MODE_COMMENT;
            return true;
        }
        return false;
    }

    private char getFirstRealChar(ContentLine line) {
        for (int i = 0, count = line.length(); i < count; i++) {
            char ch = line.charAt(i);
            if (!Character.isWhitespace(ch)) {
                return ch;
            }
        }
        return ' ';
    }

    private char getLastRealChar(ContentLine line) {
        for (int i = line.length() - 1; i > 0; i--) {
            char ch = line.charAt(i);
            if (!Character.isWhitespace(ch)) {
                return ch;
            }
        }
        return ' ';
    }

    @NonNull
    @Override
    public NewlineHandleResult handleNewline(@NonNull Content text, @NonNull CharPosition position, @Nullable Styles style, int tabSize) {
        if (mode == MODE_BRACE) {
            return handleBrace(text, position);
        } else {
            return handleComment(text, position);
        }
    }

    private NewlineHandleResult handleComment(Content text, CharPosition position) {
        int blankCount = 0;
        ContentLine line = text.getLine(position.line);
        for (int i = 0; i < position.column; i++) {
            if (Character.isWhitespace(line.charAt(i))) {
                blankCount++;
            } else {
                break;
            }
        }
        String insertText = "\n" + getTab(blankCount) + "* ";
        NewlineHandleResult result = new NewlineHandleResult(insertText, 0);
        return result;
    }

    private NewlineHandleResult handleBrace(Content text, CharPosition position) {
        int blankCount = 0;
        ContentLine line = text.getLine(position.line);
        for (int i = 0; i < position.column; i++) {
            if (Character.isWhitespace(line.charAt(i))) {
                blankCount++;
            } else {
                break;
            }
        }
        String insertText = "\n" + getTab(blankCount + 4) + "\n" + getTab(blankCount);
        NewlineHandleResult result = new NewlineHandleResult(insertText, blankCount + 1);
        return result;
    }

    private String getTab(int count) {
        String result = "";
        for (int i = 0; i < count; i++) {
            result += " ";
        }
        return result;
    }
}
