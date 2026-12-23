package com.qiplat.develop.framework.common.credential;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface CredentialDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdateCredential(CredentialEntity entity);

    @Delete
    void deleteCredential(CredentialEntity entity);

    @Query("select * from credential where entry_name = :entryName")
    CredentialEntity getCredential(String entryName);
}
