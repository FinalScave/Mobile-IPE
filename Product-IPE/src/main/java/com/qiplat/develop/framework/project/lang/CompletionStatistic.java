package com.qiplat.develop.framework.project.lang;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "completion-statistic")
public class CompletionStatistic {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;
    @ColumnInfo(name = "language")
    @NonNull
    private final String language;
    @ColumnInfo(name = "symbol")
    @NonNull
    private String symbol;
    @ColumnInfo(name = "count")
    @NonNull
    private Integer count;

    public CompletionStatistic(@NonNull String language, @NonNull String symbol, @NonNull Integer count) {
        this.language = language;
        this.symbol = symbol;
        this.count = count;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @NonNull
    public String getLanguage() {
        return language;
    }

    @NonNull
    public String getSymbol() {
        return symbol;
    }

    @NonNull
    public Integer getCount() {
        return count;
    }

    public void increaseCount() {
        count++;
    }

    @Override
    public String toString() {
        return "CompletionStatistic{" +
                "id=" + id +
                ", language='" + language + '\'' +
                ", symbol='" + symbol + '\'' +
                ", count=" + count +
                '}';
    }
}
