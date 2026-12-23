package com.rapid.api.project.structure;

import android.graphics.drawable.Drawable;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.icon.IconService;
import com.rapid.api.graphics.icon.Icon;
import com.rapid.framework.Rapid;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.vfs.VirtualFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 工程结构代码导航项
 * @author Scave
 */
public abstract class BasePSNavigation extends BasePSExpandableObject implements PSNavigation {

    private final String name;
    private final Position position;
    private List<BasePSNavigation> children;

    public BasePSNavigation(VirtualFile pointerVirtualFile, String name, Position position) {
        super(new NavigationVirtualFilePointer(pointerVirtualFile, name, position));
        this.name = name;
        this.position = position;
    }

    @Override
    public boolean hasChildren() {
        return children != null && children.size() > 0;
    }

    @Override
    public List<? extends PSObject> listChildren(List<PSObjectFilter> filters) {
        return children;
    }

    public void addChildren(BasePSNavigation child) {
        if (children == null) {
            children = new ArrayList<>();
        }
        this.children.add(child);
    }

    @Override
    public Position getPosition() {
        return position;
    }

    @Override
    public boolean isDirectory() {
        return hasChildren();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean sortChildren() {
        return false;
    }

    @Override
    public int compareTo(PSObject o) {
        if (o instanceof BasePSNavigation) {
            return name.compareTo(((BasePSNavigation) o).name);
        } else {
            return -1;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        BasePSNavigation that = (BasePSNavigation) o;
        return Objects.equals(name, that.name) && Objects.equals(position, that.position) && Objects.equals(children, that.children);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, position, children);
    }


    protected Drawable getIcon(String key) {
        Icon icon = Rapid.getInstance().getService(CommonServiceKeys.ICON).getIcon(key);
        if (icon == null) {
            return null;
        }
        return icon.getDrawable();
    }

    protected Drawable getFileIcon(String key) {
        IconService provider = Rapid.getInstance().getService(CommonServiceKeys.ICON);
        Icon fileIcon = provider.getFileIcon(key);
        if (fileIcon == null) {
            return null;
        }
        return fileIcon.getDrawable();
    }
}
