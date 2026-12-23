package com.rapid.api.lang.engine.baseModel;

import com.rapid.framework.data.document.Position;
import com.rapid.framework.vfs.VirtualFile;

public class CursorParams {
    /**
     * 文档所处文件
     */
    public VirtualFile virtualFile;
    /**
     * 所处位置信息
     */
    public Position position;
    /**
     * 当前行文本
     */
    public String lineText;
}
