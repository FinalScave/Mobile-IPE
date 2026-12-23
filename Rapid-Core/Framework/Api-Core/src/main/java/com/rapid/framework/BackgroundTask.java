package com.rapid.framework;

import android.os.Handler;
import android.os.Looper;

import com.rapid.util.function.Consumer;
import com.rapid.util.function.Supplier;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 后台任务工具类，建议所有轻量异步任务都使用这个类，避免造成资源浪费
 */
public final class BackgroundTask {
    private final static BackgroundTask INSTANCE = new BackgroundTask();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private ExecutorService executorService = Executors.newFixedThreadPool(2);

    /**
     * 获取BackgroundTask单例
     * @return BackgroundTask单例
     */
    public static BackgroundTask getInstance() {
        return INSTANCE;
    }

    /**
     * 执行指定任务
     * @param runnable Runnable
     */
    public void execute(Runnable runnable) {
        executorService.execute(runnable);
    }

    /**
     * 执行指定任务
     * @param runnable Runnable
     */
    public void submit(Runnable runnable) {
        executorService.submit(runnable);
    }

    public void post(Runnable runnable) {
        mainHandler.post(runnable);
    }

    public void postDelayed(Runnable runnable, long delayTimeMs) {
        mainHandler.postDelayed(runnable, delayTimeMs);
    }

    /**
     * 在子线程生产，主线程接收
     * @param supplier 生产者
     * @param consumer 消费者
     */
    public <T> void produce(Supplier<T> supplier, Consumer<T> consumer) {
        executorService.execute(() -> {
            T t = supplier.get();
            mainHandler.post(() -> {
                consumer.accept(t);
            });
        });
    }
}
