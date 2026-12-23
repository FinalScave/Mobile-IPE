package com.rapid.api.project.component;

public final class PersistenceConfig {
    public String file;
    public String tag;

    public PersistenceConfig() {
    }

    public PersistenceConfig(String file) {
        this.file = file;
    }

    public PersistenceConfig(String file, String tag) {
        this.file = file;
        this.tag = tag;
    }
}
