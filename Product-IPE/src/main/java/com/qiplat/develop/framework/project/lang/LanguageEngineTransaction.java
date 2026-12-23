package com.qiplat.develop.framework.project.lang;

import androidx.room.Room;

import com.rapid.api.Platform;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class LanguageEngineTransaction {
    // 事务的线程
    private ExecutorService executor;
    private Map<String, CompletionStatisticMap> cachedCompletionStatistics = new HashMap<>();
    private Map<String, CompletionStatisticMap> newAddedCompletionStatistics = new HashMap<>();
    private final LanguageEngineDatabase database;

    public LanguageEngineTransaction() {
        this.database = Room.databaseBuilder(
                Platform.getApplicationContext(),
                LanguageEngineDatabase.class,
                "language-engine"
        ).allowMainThreadQueries().build();
    }

    public void open() {
        this.executor = Executors.newSingleThreadExecutor();
        scanCompletionStatistics();
    }

    public void close() {
        executor.shutdown();
    }

    protected CompletionStatistic getStatistic(String language, String symbol) {
        CompletionStatistic result = null;
        CompletionStatisticMap map = newAddedCompletionStatistics.get(language);
        if (map != null) {
            result = map.get(symbol);
        }
        if (result != null) {
            return result;
        }
        map = cachedCompletionStatistics.get(language);
        if (map != null) {
            result = map.get(symbol);
        }
        return result;
    }

    protected void addStatistic(String language, String symbol) {
        if (language == null || symbol == null) {
            return;
        }
        CompletionStatistic entity = null;
        CompletionStatisticMap map = newAddedCompletionStatistics.get(language);
        if (map == null) {
            map = new CompletionStatisticMap();
            newAddedCompletionStatistics.put(language, map);
        }
        entity = map.get(symbol);
        if (entity == null) {
            CompletionStatisticMap cacheMap = cachedCompletionStatistics.get(language);
            if (cacheMap != null) {
                entity = cacheMap.get(symbol);
            }
        }
        if (entity == null) {
            entity = new CompletionStatistic(language, symbol, 0);
        }
        entity.increaseCount();
        map.put(symbol, entity);
    }

    protected void syncLocalStatistics() {
        if (newAddedCompletionStatistics.isEmpty()) {
            return;
        }
        executor.execute(() -> {
            // 将本次新增的统计同步到内存缓存
            for (Map.Entry<String, CompletionStatisticMap> entry : newAddedCompletionStatistics.entrySet()) {
                CompletionStatisticMap map = cachedCompletionStatistics.get(entry.getKey());
                if (map == null) {
                    map = new CompletionStatisticMap();
                    cachedCompletionStatistics.put(entry.getKey(), map);
                }
                map.putAll(entry.getValue());
            }
            // 将本次新增的统计同步到数据库并清除
            for (CompletionStatisticMap map : newAddedCompletionStatistics.values()) {
                for (CompletionStatistic statistic : map.values()) {
                    database.completionStatisticsDao().insertOrUpdateStatistic(statistic);
                }
            }
            newAddedCompletionStatistics.clear();
        });
    }

    private void scanCompletionStatistics() {
        executor.execute(() -> {
            List<CompletionStatistic> allStatistics = database.completionStatisticsDao().getAllStatistics();
            for (CompletionStatistic statistic : allStatistics) {
                CompletionStatisticMap map = cachedCompletionStatistics.get(statistic.getLanguage());
                if (map == null) {
                    map = new CompletionStatisticMap();
                    cachedCompletionStatistics.put(statistic.getLanguage(), map);
                }
                map.put(statistic.getSymbol(), statistic);
            }
        });
    }
}
