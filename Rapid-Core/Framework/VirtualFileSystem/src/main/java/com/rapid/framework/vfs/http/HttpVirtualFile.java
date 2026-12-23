package com.rapid.framework.vfs.http;

import com.rapid.framework.vfs.AbstractVirtualFile;
import com.rapid.framework.vfs.AsyncVirtualFile;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFileSystem;
import com.rapid.util.file.FileUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;

public class HttpVirtualFile extends AbstractVirtualFile implements AsyncVirtualFile {
    private final String url;

    public HttpVirtualFile(String url) {
        this.url = url;
    }

    @Override
    public String getName() {
        return FileUtils.getFileName(url);
    }

    @Override
    public boolean isFile() {
        return true;
    }

    @Override
    public boolean isDirectory() {
        return false;
    }

    @Override
    public boolean isReadOnly() {
        return true;
    }

    @Override
    public VirtualFile getParent() {
        return null;
    }

    @Override
    public VirtualFile[] listChildren() {
        return null;
    }

    @Override
    public InputStream openInputStream() throws IOException {
        URL netUrl = new URL(url);
        HttpURLConnection urlConnection = (HttpURLConnection) netUrl.openConnection();
        urlConnection.setRequestMethod("GET");
        if (urlConnection.getResponseCode() == HttpURLConnection.HTTP_OK) {
            return urlConnection.getInputStream();
        }
        return null;
    }

    @Override
    public OutputStream openOutputStream() throws IOException {
        throw new IOException("Cannot open OutputStream for HttpVirtualFile");
    }

    @Override
    public URI asURI() {
        return URI.create(url);
    }

    @Override
    public VirtualFileSystem getFileSystem() {
        return HttpVirtualFileSystem.getInstance();
    }
}
