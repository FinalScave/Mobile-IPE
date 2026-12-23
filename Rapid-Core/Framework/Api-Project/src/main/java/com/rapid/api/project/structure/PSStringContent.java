package com.rapid.api.project.structure;

import android.graphics.drawable.Drawable;

import com.rapid.framework.vfs.text.TextVirtualFile;

import java.io.InputStream;
import java.util.Objects;

/**
 * 工程结构文件
 * @author Scave
 */
public class PSStringContent extends BasePSObject {

    private final String name;
    private final String content;

    public PSStringContent(String name, String content) {
        super(new TextVirtualFile(name, content));
        this.name = name;
        this.content = content;
    }

    public PSStringContent(String name, String content, InputStream inputStream) {
        super(new TextVirtualFile(name, content, inputStream));
        this.name = name;
        this.content = content;
    }

    @Override
    public boolean isDirectory() {
        return false;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Drawable getIcon() {
        return null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        PSStringContent that = (PSStringContent) o;
        return Objects.equals(name, that.name) && Objects.equals(content, that.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, content);
    }

    @Override
    public int compareTo(PSObject o) {
        return 0;
    }
}
