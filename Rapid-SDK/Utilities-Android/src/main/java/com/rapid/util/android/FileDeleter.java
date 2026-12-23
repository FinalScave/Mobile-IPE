package com.rapid.util.android;

import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * @author XiaYu
 */
public class FileDeleter {

    private DeletingCallback mDeletingCallback;

    public interface DeletingCallback {
        //清除进度
        void progress(int count, String msg);

        //清除完毕
        void complete(int count, long duration);

        //被取消
        void canceled(int count, long duration);
    }

    //停止清理
    public void stopClear() {
        executing = false;
        isCancelled.set(true);
        deleteExecutor.shutdownNow();
    }

    private void notifyComplete(int count, long duration) {
        new Handler(Looper.getMainLooper()).post(() -> {
            if (!isCancelled.get()) {
                mDeletingCallback.complete(count, duration);
            } else {
                mDeletingCallback.canceled(count, duration);
            }
        });
    }

    //释放实例
    public void destroy() {
        stopClear();
        try {
            if (!deleteExecutor.isShutdown()) {
                deleteExecutor.shutdownNow();
                deleteExecutor.awaitTermination(1, TimeUnit.SECONDS);
            }
        } catch (Exception e) {

        }
    }

    private final ExecutorService deleteExecutor = Executors
            .newFixedThreadPool(Math.max(Runtime.getRuntime().availableProcessors(), 4));
    private final AtomicBoolean isCancelled = new AtomicBoolean(false);
    private final AtomicLong deletedCount = new AtomicLong(0);
    private final AtomicLong lastUpdateTime = new AtomicLong(0);
    private static final long PROGRESS_UPDATE_INTERVAL = 150;
    private long startTime;
    private int currentLevel = 0;

    //开始清除
    public void startClear(File targetFolder, DeletingCallback m) {
        this.mDeletingCallback = m;
        if (targetFolder == null || !targetFolder.exists()) {
            notifyComplete(0, 0);
            return;
        }

        startTime = System.currentTimeMillis();
        deletedCount.set(0);
        isCancelled.set(false);

        new Thread(() -> {
            Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
            try {
                streamDeleteByLevel(targetFolder);

                deleteExecutor.shutdown();
                boolean terminated = deleteExecutor.awaitTermination(30, TimeUnit.SECONDS);

            } catch (Exception e) {

            } finally {
                long endTime = System.currentTimeMillis();
                notifyComplete((int) deletedCount.get(), endTime - startTime);

            }
        }, "CacheCleaner-Thread").start();
    }

    private void streamDeleteByLevel(File rootFolder) {
        if (isCancelled.get())
            return;

        Queue<File> folderQueue = new LinkedList<>();
        folderQueue.add(rootFolder);
        List<File> allFolders = new LinkedList<>();

        currentLevel = 0;

        while (!folderQueue.isEmpty() && !isCancelled.get()) {
            currentLevel++;
            int currentLevelSize = folderQueue.size();
            List<File> currentLevelSmallFiles = new ArrayList<>(currentLevelSize * 10); // 预分配
            List<File> currentLevelLargeFiles = new ArrayList<>(currentLevelSize * 2);

            for (int i = 0; i < currentLevelSize; i++) {
                if (isCancelled.get())
                    break;

                File currentFolder = folderQueue.poll();
                allFolders.add(currentFolder);

                File[] files = currentFolder.listFiles();
                if (files == null)
                    continue;

                // 分类处理当前文件夹下的文件
                for (File file : files) {
                    if (isCancelled.get())
                        break;

                    if (file.isDirectory()) {
                        folderQueue.add(file);
                    } else {
                        if (file.length() < 1024 * 1024) {
                            currentLevelSmallFiles.add(file);
                        } else {
                            currentLevelLargeFiles.add(file);
                        }
                    }
                }

                updateProgressIfNeeded("正在扫描第 " + currentLevel + " 层...");
            }

            if (!currentLevelSmallFiles.isEmpty() && !isCancelled.get()) {
                updateProgressIfNeeded("正在删除第 " + currentLevel + " 层小文件...");
                deleteSmallFilesDynamicBatch(currentLevelSmallFiles);
            }

            if (!currentLevelLargeFiles.isEmpty() && !isCancelled.get()) {
                updateProgressIfNeeded("正在删除第 " + currentLevel + " 层大文件...");
                for (File file : currentLevelLargeFiles) {
                    if (isCancelled.get())
                        break;
                    deleteFileEnhanced(file);
                }
            }

            currentLevelSmallFiles.clear();
            currentLevelLargeFiles.clear();
        }

        if (!allFolders.isEmpty() && !isCancelled.get()) {
            updateProgressIfNeeded("正在清理空文件夹...");
            deleteFoldersReverse(allFolders);
        }
    }

    private void deleteSmallFilesDynamicBatch(List<File> smallFiles) {
        if (smallFiles.isEmpty() || isCancelled.get())
            return;

        int fileCount = smallFiles.size();
        int availableProcessors = Runtime.getRuntime().availableProcessors();

        int optimalThreadCount;
        int optimalBatchSize;

        if (fileCount < 500) {
            optimalThreadCount = Math.min(availableProcessors, 2);
            optimalBatchSize = Math.max(fileCount / optimalThreadCount, 30);
        } else if (fileCount < 5000) {
            optimalThreadCount = availableProcessors;
            optimalBatchSize = Math.max(fileCount / optimalThreadCount, 80);
        } else {
            optimalThreadCount = Math.min(availableProcessors * 2, 8);
            optimalBatchSize = Math.max(fileCount / optimalThreadCount, 150);
        }

        optimalBatchSize = Math.min(optimalBatchSize, 500);
        optimalBatchSize = Math.max(optimalBatchSize, 20);

        for (int i = 0; i < fileCount; i += optimalBatchSize) {
            if (isCancelled.get())
                break;

            final int start = i;
            final int end = Math.min(i + optimalBatchSize, fileCount);
            final List<File> batch = new ArrayList<>(smallFiles.subList(start, end));

            deleteExecutor.submit(() -> {
                for (File file : batch) {
                    if (isCancelled.get())
                        return;
                    deleteFileEnhanced(file);
                }
            });
        }

    }

    private void deleteFileEnhanced(File file) {
        if (!file.exists()) {
            deletedCount.incrementAndGet();
            return;
        }

        int retryCount = 0;
        boolean success = false;

        while (retryCount < 3 && !success && !isCancelled.get()) {
            try {
                if (file.delete()) {
                    deletedCount.incrementAndGet();
                    success = true;
                    updateProgressIfNeeded(null);
                    break;
                }

                retryCount++;
                if (retryCount < 3) {
                    switch (retryCount) {
                    case 1:
                        System.gc();
                        Thread.sleep(1);
                        break;
                    case 2:
                        file.setWritable(true);
                        file.setReadable(true);
                        Thread.sleep(3);
                        break;
                    }
                }
            } catch (Exception e) {
                retryCount++;
                try {
                    Thread.sleep(2);
                } catch (InterruptedException ie) {
                    break;
                }
            }
        }

        if (!success && file.exists()) {
            try {
                if (file.delete()) {
                    deletedCount.incrementAndGet();
                }
            } catch (Exception ignored) {

            }
        }
    }

    private void deleteFoldersReverse(List<File> allFolders) {
        if (allFolders.isEmpty() || isCancelled.get())
            return;

        for (int i = allFolders.size() - 1; i >= 0; i--) {
            if (isCancelled.get())
                break;

            File folder = allFolders.get(i);
            deleteFileEnhanced(folder);
        }
    }

    private void updateProgressIfNeeded(String message) {
        long currentTime = System.currentTimeMillis();
        long lastTime = lastUpdateTime.get();

        if (currentTime - lastTime > PROGRESS_UPDATE_INTERVAL || message != null) {
            if (lastUpdateTime.compareAndSet(lastTime, currentTime)) {
                final int count = (int) deletedCount.get();
                final String msg = message != null ? message : "已删除 " + count + " 个文件";

                new Handler(Looper.getMainLooper()).post(() -> {
                    mDeletingCallback.progress(count, msg);
                });
            }
        }
    }

    public boolean executing = false;
}