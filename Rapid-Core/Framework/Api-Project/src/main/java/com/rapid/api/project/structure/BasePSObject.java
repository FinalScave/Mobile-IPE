package com.rapid.api.project.structure;

import android.graphics.drawable.Drawable;

import com.rapid.framework.vfs.VirtualFile;

import java.util.Objects;

/**
 * PSObject实现类
 * @author Scave
 */
public abstract class BasePSObject implements PSObject {
    protected VirtualFile virtualFile;

    public BasePSObject(VirtualFile virtualFile) {
        this.virtualFile = virtualFile;
    }

    @Override
    public VirtualFile getVirtualFile() {
        return virtualFile;
    }

    @Override
    public String getExtension() {
        String name = getName();
        int index = name.lastIndexOf('.');
        if (index != -1) {
            name = name.substring(index + 1);
            return name;
        }
        return name;
    }

    public abstract boolean isDirectory();

    public abstract String getName();

    public abstract Drawable getIcon();

    public final boolean isExpandable() {
        if (this instanceof PSExpandableObject) {
            return isDirectory() || ((PSExpandableObject) this).hasExtraExpansionCase();
        }
        return false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PSObject)) return false;
        PSObject object = (PSObject) o;
        return Objects.equals(virtualFile, object.getVirtualFile());
    }

    @Override
    public int hashCode() {
        return Objects.hash(virtualFile);
    }
}
