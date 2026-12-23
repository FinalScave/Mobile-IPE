package com.rapid.api.project.structure;

import android.graphics.drawable.Drawable;

import com.rapid.framework.vfs.zip.ZipVirtualFile;
import com.rapid.util.collection.CollectionUtils;

import java.util.List;
import java.util.Objects;

/**
 * 工程结构归档文件条目
 *
 * @author Scave
 */
public class PSZipEntry extends BasePSExpandableObject {
    private List<PSZipEntry> children;

    public PSZipEntry(ZipVirtualFile virtualFile) {
        super(virtualFile);
    }

    @Override
    public boolean isDirectory() {
        return virtualFile.isDirectory();
    }

    @Override
    public String getName() {
        return virtualFile.getName();
    }

    @Override
    public Drawable getIcon() {
        return null;
    }

    @Override
    public List<PSZipEntry> listChildren(List<PSObjectFilter> filters) {
        if (children == null) {
            children = CollectionUtils.convert(virtualFile.listChildren(), virtualFile -> {
                return new PSZipEntry((ZipVirtualFile) virtualFile);
            }, source -> canAccept(source, filters));
        }
        return children;
    }

    @Override
    public int compareTo(PSObject o) {
        if (isDirectory() && !o.isDirectory()) {
            return -1;
        } else if (!isDirectory() && o.isDirectory()) {
            return 1;
        }
        return getName().compareTo(o.getName());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        PSZipEntry that = (PSZipEntry) o;
        return Objects.equals(children, that.children);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), children);
    }
}