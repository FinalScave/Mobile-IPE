package cn.tiecode.foundation.lang.tie.operator;

import com.rapid.api.Platform;
import com.rapid.api.framework.project.lang.DefaultOperatorProvider;
import com.tiecode.setting.TiecodeSettingsBuilder;

public class TiecodeOperatorProvider extends DefaultOperatorProvider {
    public final static char[] TIECODE_DEF_OPS = {
            '(', ')', '.', ',', '=', '"', ':', '[', ']',
            '@', '+', '-', '/', '*', '#', '<', '>', ';', '{', '}', '!', '|',
            '&', '?', '%', '^'
    };
    public static char[] operators = null;

    @Override
    public char[] getOperators() {
        if (operators == null) {
            String opString = Platform.getSharedPreferences().getString(TiecodeSettingsBuilder.KEY_OPERATORS);
            if (opString != null) {
                operators = opString.toCharArray();
            } else {
                operators = TIECODE_DEF_OPS;
            }
        }
        return operators;
    }
}
