package studio.java.base.lang.java;

import com.rapid.api.Platform;
import com.rapid.api.component.widget.editor.Editor;
import com.rapid.api.framework.project.lang.OperatorProvider;
import com.rapid.framework.data.SharedPreferences;

import studio.java.setting.JavaSeriesSettingsBuilder;

public class JavaOperatorProvider implements OperatorProvider {

    public static char[] JAVA_OPERATORS = {
            '(', ')', '.', ',', '=', ';',
            '"', '{', '}', '[', ']', ':',
            '+', '-', '/', '*', '@', '\'',
            '<', '>', '!', '|', '&', '?', '%', '^'
    };
    @Override
    public char[] getOperators() {
        SharedPreferences sharedPreferences = Platform.getSharedPreferences();
        String operatorStr = sharedPreferences.getString(JavaSeriesSettingsBuilder.OPERATORS);
        return operatorStr != null ? operatorStr.toCharArray() : JAVA_OPERATORS;
    }

    @Override
    public void performClick(Editor editor, char ch) {
        editor.paste(String.valueOf(ch));
    }
}
