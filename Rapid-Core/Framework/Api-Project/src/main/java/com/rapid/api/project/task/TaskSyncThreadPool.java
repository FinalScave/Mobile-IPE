package com.rapid.api.project.task;

import com.rapid.api.logging.Logger;
import com.rapid.api.project.task.exception.TaskInterruptError;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 同步线程池，等待所有任务同步执行完毕
 */
public final class TaskSyncThreadPool {
    private int maxThreadCount;
    private List<Runnable> runnables = new ArrayList<>();

    public TaskSyncThreadPool(int maxThreadCount) {
        this.maxThreadCount = maxThreadCount;
    }

    /**
     * 提交一个任务，每个任务都会占用一个线程，但总线程数不会大于最大线程数
     */
    public synchronized void submit(Runnable runnable) {
        runnables.add(runnable);
    }

    /**
     * 执行所有Runnable，并同步等待执行完毕
     */
    public boolean executeAll(Logger logger) throws TaskInterruptError {
        AtomicReference<Throwable> eRef = new AtomicReference<>();
        CountDownLatch countDownLatch = new CountDownLatch(runnables.size());
        ExecutorService executor = Executors.newFixedThreadPool(Math.min(maxThreadCount, runnables.size()));
        for (Runnable runnable : runnables) {
            executor.execute(() -> {
                try {
                    runnable.run();
                } catch (Throwable e) {
                    eRef.set(e);
                    logger.trace(e);
                } finally {
                    countDownLatch.countDown();
                }
            });
        }
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            throw new TaskInterruptError(e);
        }
        executor.shutdown();
        return (eRef.get() == null);
    }

    /**
     * 执行所有Runnable，并同步等待执行完毕
     * @param maxWaitTime 最长等待时间
     */
    public boolean executeAll(long maxWaitTime, Logger logger) throws TaskInterruptError {
        AtomicReference<Throwable> eRef = new AtomicReference<>();
        CountDownLatch countDownLatch = new CountDownLatch(runnables.size());
        ExecutorService executor = Executors.newFixedThreadPool(Math.min(maxThreadCount, runnables.size()));
        for (Runnable runnable : runnables) {
            executor.execute(() -> {
                try {
                    runnable.run();
                } catch (Throwable e) {
                    eRef.set(e);
                    logger.trace(e);
                } finally {
                    countDownLatch.countDown();
                }
            });
        }
        try {
            countDownLatch.await(maxWaitTime, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            throw new TaskInterruptError(e);
        }
        executor.shutdown();
        return (eRef.get() == null);
    }

    public interface ExecutionHandler {
        void onException(Throwable e);
    }
}
