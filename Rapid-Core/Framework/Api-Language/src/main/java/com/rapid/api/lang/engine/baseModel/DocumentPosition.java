package com.rapid.api.lang.engine.baseModel;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.vfs.VirtualFile;

/**
 * 当前文件+位置信息定位
 */
public class DocumentPosition {
    /**
     * 当前文件
     */
    public VirtualFile virtualFile;
    /**
     * 位置信息
     */
    public Position position;

    public DocumentPosition() {
    }

    public DocumentPosition(VirtualFile virtualFile, Position position) {
        this.virtualFile = virtualFile;
        this.position = position;
    }
}
