package com.rapid.program.impl.activation;

import androidx.collection.ArraySet;

import com.rapid.framework.program.activation.Interpreter;

import java.util.Set;

import bsh.EvalError;

public final class BeanShellInterpreter implements Interpreter {
    private final bsh.Interpreter interpreter = new bsh.Interpreter();
    private final Set<String> hasBeenSetNames = new ArraySet<>();

    @Override
    public void setVariable(String varName, Object value) {
        try {
            interpreter.set(varName, value);
            hasBeenSetNames.add(varName);
        } catch (EvalError e) {
            e.printStackTrace();
        }
    }

    @Override
    public void unsetVariable(String varName) {
        try {
            interpreter.unset(varName);
            hasBeenSetNames.remove(varName);
        } catch (EvalError e) {
            e.printStackTrace();
        }
    }

    @Override
    public void unsetAllVariables() {
        for (String name : hasBeenSetNames) {
            try {
                interpreter.unset(name);
            } catch (EvalError e) {
                e.printStackTrace();
            }
        }
        hasBeenSetNames.clear();
    }

    @Override
    public Object eval(String expr) {
        try {
            return interpreter.eval(expr);
        } catch (EvalError e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean evalBoolean(String expr, boolean defValue) {
        Object object = eval(expr);
        if (object instanceof Boolean) {
            return (boolean) object;
        }
        return defValue;
    }
}
