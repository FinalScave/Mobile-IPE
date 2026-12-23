package com.rapid.framework.data.link;

import java.io.File;
import java.net.URI;

public class FileLink implements HyperLink {
    private File file;

    public FileLink(File file) {
        this.file = file;
    }

    public File getFile() {
        return file;
    }

    @Override
    public String getName() {
        return file.getName();
    }

    @Override
    public URI asURI() {
        return file.toURI();
    }
}
