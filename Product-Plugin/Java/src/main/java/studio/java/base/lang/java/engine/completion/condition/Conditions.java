package studio.java.base.lang.java.engine.completion.condition;

import org.openjdk.source.util.TreePath;

import studio.java.base.lang.java.compiler.CompileTask;

public final class Conditions {
    public final static NewAnonymousClassCondition NEW_ANONYMOUS_CLASS_CONDITION = new NewAnonymousClassCondition();

    public static boolean isNewAnonymousClass(TreePath path, CompileTask task) {
        return NEW_ANONYMOUS_CLASS_CONDITION.test(path, task);
    }
}
