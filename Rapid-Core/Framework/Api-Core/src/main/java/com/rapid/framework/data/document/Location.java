package com.rapid.framework.data.document;

import com.rapid.framework.vfs.VirtualFile;

/**
 * 指向一个文件和具体位置区间
 * @author Scave
 */
public class Location {

    /**
     * 指向的虚拟文件地址
     */
    public VirtualFile virtualFile;

    /**
     * 位置区间
     */
    public Range range;

    public Location() {
    }

    public Location(VirtualFile virtualFile, Range range) {
        this.virtualFile = virtualFile;
        this.range = range;
    }
}
