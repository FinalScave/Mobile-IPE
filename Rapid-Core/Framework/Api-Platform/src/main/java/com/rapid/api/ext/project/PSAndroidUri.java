package com.rapid.api.ext.project;

import android.graphics.drawable.Drawable;
import android.net.Uri;

import com.rapid.api.ext.vfs.AndroidUriVirtualFile;
import com.rapid.api.project.structure.BasePSExpandableObject;
import com.rapid.api.project.structure.PSCheckedNewChildObject;
import com.rapid.api.project.structure.PSObject;
import com.rapid.api.project.structure.PSObjectFilter;
import com.rapid.util.file.FileUtils;

import java.util.List;
import java.util.Objects;

/**
 * 工程结构文件
 * @author Scave
 */
public class PSAndroidUri extends BasePSExpandableObject implements PSCheckedNewChildObject {

    private final Uri uri;

    public PSAndroidUri(Uri uri) {
        super(new AndroidUriVirtualFile(uri));
        this.uri = uri;
    }

    @Override
    public boolean isDirectory() {
        return false;
    }

    @Override
    public String getName() {
        return FileUtils.getFileName(uri.getPath());
    }

    @Override
    public Drawable getIcon() {
        return null;
    }

    @Override
    public List<? extends PSObject> listChildren(List<PSObjectFilter> filters) {
        return null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        PSAndroidUri that = (PSAndroidUri) o;
        return Objects.equals(uri, that.uri);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), uri);
    }

    @Override
    public int compareTo(PSObject o) {
        return 0;
    }

    @Override
    public boolean addChild(PSObject child) {
        return true;
    }
}
