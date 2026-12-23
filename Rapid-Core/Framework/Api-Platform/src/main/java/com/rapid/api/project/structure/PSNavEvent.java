package com.rapid.api.project.structure;

import android.graphics.drawable.Drawable;

import com.rapid.api.framework.common.icon.IconService;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.vfs.VirtualFile;

/**
 * 事件导航
 * @author Scave
 */
public class PSNavEvent extends BasePSNavigation {

    public PSNavEvent(VirtualFile pointerVirtualFile, String name, Position position) {
        super(pointerVirtualFile, name, position);
    }

    @Override
    public Drawable getIcon() {
        return getIcon(IconService.COMPLETION_ICON_BLUE);
    }
}
