package com.qiplat.develop.framework.common.credential;

import androidx.room.Room;

import com.rapid.api.Platform;
import com.rapid.api.ext.framework.BaseService;
import com.rapid.api.framework.common.credential.Credential;
import com.rapid.api.framework.common.credential.CredentialAttrs;
import com.rapid.api.framework.common.credential.CredentialManager;
import com.rapid.util.crypto.CryptoUtils;
import com.rapid.util.text.StringUtils;

public class CredentialManagerImpl extends BaseService implements CredentialManager {
    private CredentialDatabase database;

    public CredentialManagerImpl() {
        this.database = Room.databaseBuilder(
                Platform.getApplicationContext(),
                CredentialDatabase.class,
                "credential"
        ).allowMainThreadQueries().build();
    }

    @Override
    public CredentialAttrs createAttrs(Object requester, String key) {
        return new CredentialAttrs(requester, key);
    }

    @Override
    public void set(CredentialAttrs attrs, Credential credential) {
        try {
            String secret = getSecret();
            String username = CryptoUtils.rc4Encrypt(credential.username, secret);
            String password = CryptoUtils.rc4Encrypt(credential.password, secret);
            String keyName = computeKeyName(attrs);
            CredentialEntity entity = new CredentialEntity(keyName, username, password);
            database.credentialDao().insertOrUpdateCredential(entity);
        } catch (Exception e) {
            // ignore
        }
    }

    @Override
    public void setPassword(CredentialAttrs attrs, String password) {
        set(attrs, new Credential("", password));
    }

    @Override
    public Credential get(CredentialAttrs attrs) {
        try {
            String keyName = computeKeyName(attrs);
            CredentialEntity entity = database.credentialDao().getCredential(keyName);
            if (entity == null) {
                return null;
            }
            String username = "";
            String password = "";
            String secret = getSecret();
            if (!StringUtils.isEmpty(entity.getUsername())) {
                username = CryptoUtils.rc4Decrypt(entity.getUsername(), secret);
            }
            if (!StringUtils.isEmpty(entity.getPassword())) {
                password = CryptoUtils.rc4Decrypt(entity.getPassword(), secret);
            }
            return new Credential(username, password);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public String getPassword(CredentialAttrs attrs) {
        Credential credential = get(attrs);
        if (credential != null) {
            return credential.password;
        }
        return null;
    }

    private static String computeKeyName(CredentialAttrs attrs) {
        String alias = "";
        Object requester = attrs.getRequester();
        if (requester != null) {
            if (requester instanceof Class) {
                alias += ((Class<?>) requester).getName();
            } else {
                alias += requester.getClass().getName();
            }
        }
        alias += attrs.getKey();
        return CryptoUtils.md5(alias);
    }

    private static String getSecret() {
        return "qistudio";
    }
}
