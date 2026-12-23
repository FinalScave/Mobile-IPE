package cn.tiecode.foundation.lang.tie;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import cn.tiecode.compiler.TCIDEService;
import cn.tiecode.compiler.foundation.TCPosition;
import io.github.rosemoe.sora.lang.smartEnter.NewlineHandleResult;
import io.github.rosemoe.sora.lang.smartEnter.NewlineHandler;
import io.github.rosemoe.sora.lang.styling.Styles;
import io.github.rosemoe.sora.text.CharPosition;
import io.github.rosemoe.sora.text.Content;

/**
 * 换行处理器
 * @author Scave
 */
public class TieNewLineHandler implements NewlineHandler {
    private String insertText;

    public TieNewLineHandler() {
    }

    @Override
    public boolean matchesRequirement(@NonNull Content text, @NonNull CharPosition position, @Nullable Styles style) {
        insertText = null;
        if (text.getColumnCount(position.line) == position.column) {
            String line = text.getLine(position.line).toString().trim();
            if (!isBlockStartLine(line)) {
                return false;
            }
            insertText = TCIDEService.newLine(text.toString(), new TCPosition(position.line, position.column));
            return !insertText.isEmpty();
        }
        return false;
    }

    @NonNull
    @Override
    public NewlineHandleResult handleNewline(@NonNull Content text, @NonNull CharPosition position, @Nullable Styles style, int tabSize) {
        if (insertText == null) {
            return null;
        }
        String closeText = insertText;
        insertText = null;
        String indent = getIndent(closeText);
        String resultText = "\n" + indent + "\t" + "\n" + closeText;
        return new NewlineHandleResult(resultText, closeText.length() + 1);
    }

    private static boolean isBlockStartLine(String line) {
        return line.startsWith("类")
                || line.startsWith("方法")
                || line.startsWith("事件")
                || line.startsWith("属性读")
                || line.startsWith("属性写")
                || line.startsWith("如果")
                || line.startsWith("假如")
                || line.startsWith("循环");
    }

    private static String getIndent(String text) {
        int end = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '\t') {
                end++;
            } else {
                break;
            }
        }
        return text.substring(0, end);
    }
}
