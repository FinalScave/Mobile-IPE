package studio.java.base.lang.java.engine.completion.condition;

import studio.java.base.lang.java.compiler.CompileTask;

public interface Condition<T> {
    boolean test(T target, CompileTask task);
}
