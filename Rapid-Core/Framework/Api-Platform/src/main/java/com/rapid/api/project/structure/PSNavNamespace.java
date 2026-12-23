package com.rapid.api.project.structure;

import android.graphics.drawable.Drawable;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.vfs.VirtualFile;

/**
 * 命名空间导航
 * @author Scave
 */
public class PSNavNamespace extends BasePSNavigation {

    public PSNavNamespace(VirtualFile pointerVirtualFile, String name, Position position) {
        super(pointerVirtualFile, name, position);
    }

    @Override
    public Drawable getIcon() {
        return null;
    }
}
