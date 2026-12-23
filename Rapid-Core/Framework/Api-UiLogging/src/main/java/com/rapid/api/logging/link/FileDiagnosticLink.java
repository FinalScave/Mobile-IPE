package com.rapid.api.logging.link;

import com.rapid.framework.data.link.FileLink;

import java.io.File;

public class FileDiagnosticLink extends FileLink {
    public final int line;
    public final int column;

    public FileDiagnosticLink(File file, int line, int column) {
        super(file);
        this.line = line;
        this.column = column;
    }
}
