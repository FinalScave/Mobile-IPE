package com.rapid.api.project.structure;

import android.graphics.drawable.Drawable;

import com.rapid.api.framework.common.icon.IconService;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.vfs.VirtualFile;

/**
 * 类导航
 * @author Scave
 */
public class PSNavClass extends BasePSNavigation {

    public PSNavClass(VirtualFile pointerVirtualFile, String name, Position position) {
        super(pointerVirtualFile, name, position);
    }

    @Override
    public Drawable getIcon() {
        return getIcon(IconService.COMPLETION_ICON_SYMBOL);
    }
}
