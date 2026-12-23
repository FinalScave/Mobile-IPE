package com.qiplat.develop.framework.project.lang;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {CompletionStatistic.class}, version = 1, exportSchema = false)
public abstract class LanguageEngineDatabase extends RoomDatabase {
    public abstract CompletionStatisticDao completionStatisticsDao();
}
