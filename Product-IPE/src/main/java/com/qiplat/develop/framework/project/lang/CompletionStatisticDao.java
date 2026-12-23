package com.qiplat.develop.framework.project.lang;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface CompletionStatisticDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdateStatistic(CompletionStatistic entity);

    @Delete
    void deleteStatistic(CompletionStatistic entity);

    @Query("select * from `completion-statistic` where language = :lang and symbol = :symbol")
    CompletionStatistic getStatistic(String lang, String symbol);

    @Query("select * from `completion-statistic`")
    List<CompletionStatistic> getAllStatistics();

    @Query("select * from `completion-statistic` where language = :lang")
    List<CompletionStatistic> getLangStatistics(String lang);
}
