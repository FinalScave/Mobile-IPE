package com.rapid.api.project.file;

import java.io.File;

public class FileDifference {
    public final File file;
    public final Kind kind;

    public FileDifference(File file, Kind kind) {
        this.file = file;
        this.kind = kind;
    }

    public enum Kind {
        ADDED,
        REMOVED,
        MODIFIED
    }
}
