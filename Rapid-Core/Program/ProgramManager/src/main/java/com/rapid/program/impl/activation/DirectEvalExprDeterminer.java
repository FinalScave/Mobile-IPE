package com.rapid.program.impl.activation;

import com.rapid.framework.program.activation.Determiner;
import com.rapid.framework.program.activation.Interpreter;

public abstract class DirectEvalExprDeterminer implements Determiner {
    @Override
    public boolean shouldActivate(Interpreter interpreter, String conditionExpr) {
        return interpreter.evalBoolean(conditionExpr, false);
    }
}
