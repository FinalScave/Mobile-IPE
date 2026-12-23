package studio.java.base.lang.java.compiler;

/**
 * 代码提示处理上下文环境
 * @author Scave
 */
public final class CompileContext {
    public static boolean canceled;

    public static void resume() {
        canceled = false;
    }

    public static void cancel() {
        canceled = true;
    }

    public static void checkCanceled() {
        if (canceled) {
            throw new RuntimeException("Compile canceled!");
        }
    }
}
