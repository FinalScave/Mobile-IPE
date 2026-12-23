package com.rapid.api.project.structure;

import android.graphics.drawable.Drawable;

import com.rapid.api.framework.common.icon.IconService;
import com.rapid.framework.data.document.Position;
import com.rapid.framework.vfs.VirtualFile;

/**
 * 结构体导航
 * @author Scave
 */
public class PSNavStruct extends BasePSNavigation {

    public PSNavStruct(VirtualFile pointerVirtualFile, String name, Position position) {
        super(pointerVirtualFile, name, position);
    }

    @Override
    public Drawable getIcon() {
        return getFileIcon(IconService.COMPLETION_ICON_SYMBOL);
    }
}
