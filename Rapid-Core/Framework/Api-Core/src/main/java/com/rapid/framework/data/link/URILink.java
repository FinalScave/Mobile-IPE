package com.rapid.framework.data.link;

import com.rapid.util.net.URIUtils;

import java.net.URI;

public class URILink implements HyperLink {
    private URI uri;

    public URILink(URI uri) {
        this.uri = uri;
    }

    @Override
    public String getName() {
        return URIUtils.getURIName(uri);
    }

    @Override
    public URI asURI() {
        return uri;
    }
}
