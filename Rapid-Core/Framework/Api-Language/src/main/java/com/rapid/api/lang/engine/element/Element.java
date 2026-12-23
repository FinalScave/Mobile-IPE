package com.rapid.api.lang.engine.element;

import com.rapid.framework.data.document.Range;
import com.rapid.framework.vfs.VirtualFile;

/**
 * 工程结构元素节点
 * @author Scave
 */
public interface Element {
    /**
     * 接受Visitor访问
     */
    <R, P> R accept(ElementVisitor<R, P> visitor, P p);

    /**
     * 获取父节点元素对象
     */
    Element getParent();

    /**
     * 获取当前元素节点所处文件对象
     */
    VirtualFile getEnclosingFile();

    /**
     * 获取元素内容
     */
    CharSequence getText();

    /**
     * 获取该元素节点的位置信息
     * @return Range对象
     */
    Range getRange();
}
