package com.rapid.api.framework.common.credential;

public final class CredentialAttrs {
    private final Object requester;
    private final String key;

    public CredentialAttrs(Object requester, String key) {
        this.requester = requester;
        this.key = key;
    }

    public Object getRequester() {
        return requester;
    }

    public String getKey() {
        return key;
    }
}
