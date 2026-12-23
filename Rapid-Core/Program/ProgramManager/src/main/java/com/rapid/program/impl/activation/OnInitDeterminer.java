package com.rapid.program.impl.activation;

import com.rapid.framework.program.activation.Determiner;
import com.rapid.framework.program.activation.Interpreter;

public class OnInitDeterminer implements Determiner {
    @Override
    public boolean shouldActivate(Interpreter interpreter, String conditionExpr) {
        // onInit无需考虑条件，直接激活
        return true;
    }
}
