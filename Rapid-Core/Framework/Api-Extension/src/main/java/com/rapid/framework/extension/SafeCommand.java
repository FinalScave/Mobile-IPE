package com.rapid.framework.extension;

/**
 * 安全命令运行类
 */
public final class SafeCommand {
    /**
     * 对一个非空的对象要求安全落地运行，如果出错会给出是哪个插件
     * @param obj 对象
     * @param commander 命令运行器
     */
    public static <T> void exec(T obj, Commander<T> commander) {
        if (obj == null) {
            return;
        }
        try {
            commander.apply(obj);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 对一个非空的对象要求安全落地运行，并返回执行的返回值，如果出错会给出是哪个插件
     * @param obj 对象
     * @param commander 命令运行器
     */
    public static <T, R> R run(T obj, ValueCommander<T, R> commander) {
        if (obj == null) {
            return null;
        }
        try {
            return commander.apply(obj);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 对一个非空的对象要求安全落地运行，并返回执行的返回值，如果出错会给出是哪个插件
     * @param obj 对象
     * @param commander 命令运行器
     */
    public static <T, A, R> R runWithArg(T obj, A arg, ValueCommander2<T, A, R> commander) {
        if (obj == null) {
            return null;
        }
        try {
            return commander.apply(obj, arg);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 对一个可空的对象要求安全落地运行，如果出错会给出是哪个插件
     * @param obj 对象
     * @param commander 命令运行器
     */
    public static <T> void runNullable(T obj, Commander<T> commander) {
        try {
            commander.apply(obj);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 对一个可空的对象要求运行不稳定的api，如果出错会自动忽略
     * @param obj 对象
     * @param commander 命令运行器
     */
    public static <T> void runUnstable(T obj, Commander<T> commander) {
        if (obj == null) {
            return;
        }
        try {
            commander.apply(obj);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

    public interface Commander<T> {
        void apply(T obj);
    }

    public interface ValueCommander<T, R> {
        R apply(T obj);
    }

    public interface ValueCommander2<T, A, R> {
        R apply(T obj, A arg);
    }
}
