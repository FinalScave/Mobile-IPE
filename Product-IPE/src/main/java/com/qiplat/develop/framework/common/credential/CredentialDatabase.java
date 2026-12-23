package com.qiplat.develop.framework.common.credential;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = CredentialEntity.class, version = 1, exportSchema = false)
public abstract class CredentialDatabase extends RoomDatabase {
    public abstract CredentialDao credentialDao();
}
