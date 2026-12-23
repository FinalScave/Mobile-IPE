package com.rapid.api.project;

import android.graphics.drawable.Drawable;

import com.rapid.framework.annotation.Unstable;

import java.util.Objects;

@Unstable("Haven't decided whether to use it yet")
public class FileType {
    protected String extension;
    protected Drawable icon;

    public FileType(String extension) {
        this.extension = extension;
    }

    public FileType(String extension, Drawable icon) {
        this.extension = extension;
        this.icon = icon;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }

    public void setIcon(Drawable icon) {
        this.icon = icon;
    }

    public Drawable getIcon() {
        return icon;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FileType fileType = (FileType) o;
        return extension.equals(fileType.extension);
    }

    @Override
    public int hashCode() {
        return Objects.hash(extension);
    }
}
