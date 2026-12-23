package cn.tiecode.android.lang.java;

import com.rapid.api.component.widget.editor.Editor;
import com.rapid.api.framework.project.lang.OperatorProvider;

public class JavaOperatorProvider implements OperatorProvider {

    public static char[] JAVA_OPERATORS = {
            '(', ')', '.', ',', '=', ';',
            '"', '{', '}', '[', ']', ':',
            '+', '-', '/', '*', '@', '\'',
            '<', '>', '!', '|', '&', '?', '%', '^'
    };
    @Override
    public char[] getOperators() {
        return JAVA_OPERATORS;
    }

    @Override
    public void performClick(Editor editor, char ch) {
        editor.paste(String.valueOf(ch));
    }
}
