package com.qiplat.develop.framework.common.credential;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "credential")
public class CredentialEntity {
    @PrimaryKey
    @ColumnInfo(name = "entry_name")
    @NonNull
    private final String entryName;
    @ColumnInfo(name = "username")
    private String username;
    @ColumnInfo(name = "password")
    private String password;

    public CredentialEntity(@NonNull String entryName, String username, String password) {
        this.entryName = entryName;
        this.username = username;
        this.password = password;
    }

    public String getEntryName() {
        return entryName;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
