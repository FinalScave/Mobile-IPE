package com.rapid.api.lang.engine.baseModel;

import com.rapid.framework.data.document.Range;
import com.rapid.framework.vfs.VirtualFile;

/**
 * 当前文件+位置区间定位
 */
public class DocumentRange {
    /**
     * 文件
     */
    public VirtualFile virtualFile;
    /**
     * 位置区间
     */
    public Range range;

    public DocumentRange() {
    }

    public DocumentRange(VirtualFile virtualFile, Range range) {
        this.virtualFile = virtualFile;
        this.range = range;
    }
}
