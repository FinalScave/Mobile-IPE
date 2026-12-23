package com.rapid.api.project.task;

import android.util.Log;

import java.util.HashMap;
import java.util.Map;

/**
 * Task执行时的性能报告
 */
public class PerformanceReporter {
    private static final String TAG = "PerformanceReporter";

    // 每个记录点的起始时间戳
    private final Map<String, Long> reportSizeTimeMap = new HashMap<>();

    private static class SingletonHolder {
        static final PerformanceReporter INSTANCE = new PerformanceReporter();
    }

    public static PerformanceReporter getInstance() {
        return SingletonHolder.INSTANCE;
    }

    public void onBegin(String siteName) {
        reportSizeTimeMap.put(siteName, System.currentTimeMillis());
    }

    public void onEnd(String siteName) {
        Long startTimeLong = reportSizeTimeMap.get(siteName);
        if (startTimeLong == null) {
            throw new IllegalStateException("must call onBegin for " + siteName + " first");
        }
        reportSizeTimeMap.put(siteName, System.currentTimeMillis() - startTimeLong);
    }

    public void reset() {
        reportSizeTimeMap.clear();
    }

    public void printPerformanceReport() {
        Log.d(TAG, "========================== PerformanceReport ==========================");
        for (Map.Entry<String, Long> entry : reportSizeTimeMap.entrySet()) {
            Log.d(TAG, "site: " + entry.getKey() + " ==> " + entry.getValue() + " ms");
        }
        reset();
    }
}
