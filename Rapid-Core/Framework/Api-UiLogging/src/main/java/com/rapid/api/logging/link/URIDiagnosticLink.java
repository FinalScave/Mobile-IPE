package com.rapid.api.logging.link;

import com.rapid.framework.data.link.URILink;

import java.net.URI;

public class URIDiagnosticLink extends URILink {
    public final int line;
    public final int column;

    public URIDiagnosticLink(URI uri, int line, int column) {
        super(uri);
        this.line = line;
        this.column = column;
    }
}
