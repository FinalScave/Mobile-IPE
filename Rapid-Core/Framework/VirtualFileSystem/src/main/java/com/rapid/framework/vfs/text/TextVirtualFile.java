package com.rapid.framework.vfs.text;

import com.rapid.framework.vfs.AbstractVirtualFile;
import com.rapid.framework.vfs.StandardProtocols;
import com.rapid.framework.vfs.VirtualFile;
import com.rapid.framework.vfs.VirtualFileException;
import com.rapid.framework.vfs.VirtualFileSystem;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class TextVirtualFile extends AbstractVirtualFile {
    private String name;
    private String content;
    private InputStream inputStream;

    protected TextVirtualFile(String name) {
        this(name, "");
    }

    public TextVirtualFile(String name, String content) {
        this.name = name;
        this.content = content;
    }

    public TextVirtualFile(String name, String content, InputStream inputStream) {
        this.name = name;
        this.content = content;
        this.inputStream = inputStream;
    }

    protected void setName(String name) {
        this.name = name;
    }

    public InputStream getRealInputStream(){
        return inputStream;
    }

    @Override
    public String getName() {
        return name;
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
    public VirtualFile findChild(String name) {
        return null;
    }

    @Override
    public InputStream openInputStream() throws IOException {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public OutputStream openOutputStream() throws IOException {
        throw new VirtualFileException("Cannot open OutputStream for TextVirtualFile");
    }

    @Override
    public void delete() throws IOException {
        throw new VirtualFileException("Cannot delete TextVirtualFile");
    }

    @Override
    public void rename(String newName) throws IOException {
        throw new VirtualFileException("Cannot rename TextVirtualFile");
    }

    @Override
    public URI asURI() {
        String encodedName = name;
        if (name != null) {
            encodedName = URLEncoder.encode(name);
        }
        String encodedText = content;
        if (content != null) {
            encodedText = URLEncoder.encode(content);
        }
        return URI.create(StandardProtocols.TEXT + "://" + encodedName + "/" + encodedText);
    }

    @Override
    public VirtualFileSystem getFileSystem() {
        return TextVirtualFileSystem.getInstance();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TextVirtualFile that = (TextVirtualFile) o;
        return Objects.equals(name, that.name);
    }

    public static TextVirtualFile empty(String name) {
        return new TextVirtualFile(null, name);
    }
}
