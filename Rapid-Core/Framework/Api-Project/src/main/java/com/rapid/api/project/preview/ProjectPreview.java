package com.rapid.api.project.preview;

public interface ProjectPreview {
    String getType();

    String getTypeId();

    String getName();

    int getKind();

    long lastModified();
}
