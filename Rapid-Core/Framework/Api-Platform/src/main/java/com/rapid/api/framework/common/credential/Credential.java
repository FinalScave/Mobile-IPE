package com.rapid.api.framework.common.credential;

public class Credential {
    public final String username;
    public final String password;

    public Credential(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
